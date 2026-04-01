import http from 'k6/http';
import { check, sleep } from 'k6';

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const ciMode = (__ENV.CI_MODE || 'false').toLowerCase() === 'true';
const peakVus = Number(__ENV.PEAK_VUS || (ciMode ? 20 : 50));
const startVus = Number(__ENV.START_VUS || Math.max(1, Math.floor(peakVus * 0.1)));
const p95Threshold = Number(__ENV.P95_MS || 500);
const p99Threshold = Number(__ENV.P99_MS || 1000);
const errorRateThreshold = Number(__ENV.ERROR_RATE || 0.01);
const checkRateThreshold = Number(__ENV.CHECK_RATE || 0.99);
const warmupDuration = __ENV.WARMUP_DURATION || (ciMode ? '10s' : '30s');
const sustainDuration = __ENV.SUSTAIN_DURATION || (ciMode ? '20s' : '1m');
const cooldownDuration = __ENV.COOLDOWN_DURATION || (ciMode ? '10s' : '30s');

const stages = ciMode
    ? [
        { duration: warmupDuration, target: Math.max(1, Math.floor(peakVus * 0.5)) },
        { duration: sustainDuration, target: peakVus },
        { duration: cooldownDuration, target: 0 }
    ]
    : [
        { duration: warmupDuration, target: Math.max(1, Math.floor(peakVus * 0.4)) },
        { duration: sustainDuration, target: peakVus },
        { duration: cooldownDuration, target: 0 }
    ];

export const options = {
    scenarios: {
        api_mix: {
            executor: 'ramping-vus',
            startVUs: startVus,
            stages,
            gracefulRampDown: '10s'
        }
    },
    thresholds: {
        http_req_failed: [`rate<${errorRateThreshold}`],
        http_req_duration: [`p(95)<${p95Threshold}`, `p(99)<${p99Threshold}`],
        checks: [`rate>${checkRateThreshold}`]
    }
};

function randomInt(min, max) {
    return Math.floor(Math.random() * (max - min + 1)) + min;
}

export default function () {
    const route = Math.random();

    if (route < 0.2) {
        const res = http.get(`${baseUrl}/`, { tags: { name: 'GET /' } });
        check(res, {
            'GET / status is 200': (r) => r.status === 200,
            'GET / body is Hello World': (r) => r.body === 'Hello World!'
        });
    } else if (route < 0.65) {
        const left = randomInt(-1000, 1000);
        const right = randomInt(-1000, 1000);
        const res = http.get(`${baseUrl}/calc?left=${left}&right=${right}`, { tags: { name: 'GET /calc' } });
        check(res, {
            'GET /calc status is 200': (r) => r.status === 200,
            'GET /calc has answer': (r) => r.json('answer') !== null,
            'GET /calc answer is correct': (r) => r.json('answer') === left + right
        });
    } else if (route < 0.85) {
        const name = `user_${randomInt(1, 5000)}`;
        const res = http.get(`${baseUrl}/lucky?name=${name}`, { tags: { name: 'GET /lucky' } });
        check(res, {
            'GET /lucky status is 200': (r) => r.status === 200,
            'GET /lucky has name': (r) => r.json('name') === name,
            'GET /lucky number in range': (r) => {
                const n = r.json('luckyNumber');
                return n >= 1 && n <= 100;
            }
        });
    } else {
        const keyword = `dev${randomInt(1, 100)}`;
        const minScore = randomInt(-10, 100);
        const res = http.get(`${baseUrl}/orm/sql/mybatis-plus?keyword=${keyword}&minScore=${minScore}`, { tags: { name: 'GET /orm/sql/mybatis-plus' } });
        check(res, {
            'GET /orm/sql/mybatis-plus status is 200': (r) => r.status === 200,
            'GET /orm/sql/mybatis-plus has sql': (r) => !!r.json('sql')
        });
    }

    sleep(0.2);
}
