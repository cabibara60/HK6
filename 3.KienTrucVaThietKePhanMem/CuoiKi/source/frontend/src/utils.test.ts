import { test } from 'node:test';
import assert from 'node:assert/strict';
import { canCustomerChange, localInput, toInstant, dateInput } from './utils.ts';

test('Vietnamese time conversion is independent of the browser or runner timezone', () => {
  assert.equal(toInstant('2026-11-20T09:00'), '2026-11-20T02:00:00.000Z');
  assert.equal(localInput('2026-11-20T02:00:00Z'), '2026-11-20T09:00');
  assert.equal(dateInput(new Date('2026-11-19T18:00:00Z')), '2026-11-20');
});
test('customer actions respect the exact two-hour boundary and lifecycle', () => {
  const start = '2026-11-20T02:00:00Z', boundary = Date.parse(start) - 7200000;
  assert.equal(canCustomerChange('CONFIRMED', start, boundary), true);
  assert.equal(canCustomerChange('PENDING', start, boundary + 1), false);
  assert.equal(canCustomerChange('CHECKED_IN', start, boundary - 1000), false);
  assert.equal(canCustomerChange('CANCELLED', start, boundary - 1000), false);
});
