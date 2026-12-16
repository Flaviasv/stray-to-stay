"""Search load test for StrayToStay.

Run it against a local stack after loading perf/seed-load-test.sql:
    python perf/load_test.py
    python perf/load_test.py http://localhost:8080

It only sends GET requests and uses nothing outside the Python standard library.
"""
import concurrent.futures as cf
import statistics
import sys
import time
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:8080'

PAGES = [
    ('Pet list', '/pets'),
    ('Keyword, common', '/pets?keyword=retriever'),
    ('Keyword, rare', '/pets?keyword=maine'),
    ('Keyword, no match', '/pets?keyword=zebra'),
    ('Breed filter', '/pets?breed=husky'),
    ('Filters + city', '/pets?species=DOG&size=MEDIUM&city=Ottawa'),
    ('Last page', '/pets?keyword=quiet&page=50'),
    ('Pet detail', '/pet?id=1'),
]
SEQUENTIAL_RUNS = 100
CONCURRENT_PATHS = ['/pets?keyword=husky', '/pets?keyword=quiet']
REQUESTS_PER_USER = 40


def get(path):
    start = time.perf_counter()
    with urllib.request.urlopen(BASE + path) as resp:
        resp.read()
        code = resp.status
    return (time.perf_counter() - start) * 1000, code


def p95(times):
    times = sorted(times)
    return times[max(0, int(len(times) * 0.95) - 1)]


def main():
    for _, path in PAGES:
        for _ in range(50):
            get(path)  # warm up JSP compilation and the connection pool

    print(f'One user, {SEQUENTIAL_RUNS} requests per page')
    for name, path in PAGES:
        times = [get(path)[0] for _ in range(SEQUENTIAL_RUNS)]
        print(f'  {name:18} median {statistics.median(times):6.1f} ms   p95 {p95(times):6.1f} ms')

    for path in CONCURRENT_PATHS:
        print(f'Many users at once, {path}')
        for users in (10, 50):
            total = users * REQUESTS_PER_USER
            start = time.perf_counter()
            with cf.ThreadPoolExecutor(users) as pool:
                results = list(pool.map(lambda _: get(path), range(total)))
            wall = time.perf_counter() - start
            times = [t for t, _ in results]
            errors = sum(1 for _, code in results if code != 200)
            print(f'  {users:3} users  {total} requests  {total / wall:6.0f} req/s  '
                  f'median {statistics.median(times):6.1f} ms  p95 {p95(times):6.1f} ms  errors {errors}')


if __name__ == '__main__':
    main()
