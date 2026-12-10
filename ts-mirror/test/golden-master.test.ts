import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';

// Same contract as the Java version: identical output, character for character.
test('prints exactly what the Java program prints', () => {
  const output = execFileSync(process.execPath, [fileURLToPath(new URL('../src/main.ts', import.meta.url))], { encoding: 'utf8' });
  const golden = readFileSync(new URL('../../src/test/resources/golden-master.txt', import.meta.url), 'utf8');

  assert.equal(output.replaceAll('\r\n', '\n'), golden.replaceAll('\r\n', '\n'));
});
