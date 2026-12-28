import http from 'k6/http';
import { check, sleep } from 'k6';

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  stages: [
    { duration: '1m', target: 25 },
    { duration: '2m', target: 100 },
    { duration: '2m', target: 250 },
    { duration: '1m', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<500', 'p(99)<1000'],
    checks: ['rate>0.99'],
  },
};

export default function () {
  const response = http.get(`${baseUrl}/api/products?page=0&size=100`, {
    tags: { endpoint: 'products-list' },
  });

  check(response, {
    'list returns 200': (r) => r.status === 200,
    'list returns JSON': (r) => r.headers['Content-Type']?.includes('application/json'),
  });

  sleep(0.2);
}
