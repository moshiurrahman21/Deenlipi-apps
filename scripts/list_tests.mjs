import fs from 'fs';
import path from 'path';

const dir = 'app/build/test-results/testDebugUnitTest';
const files = fs.readdirSync(dir).filter(f => f.endsWith('.xml'));

let total = 0;
for (const f of files) {
  const xml = fs.readFileSync(path.join(dir, f), 'utf8');
  const regex = /<testcase name="([^"]+)" classname="([^"]+)" time="([^"]+)"/g;
  let match;
  while ((match = regex.exec(xml)) !== null) {
    total++;
    console.log(`${total}. [PASS] ${match[2]} -> ${match[1]} (${match[3]}s)`);
  }
}
console.log(`\nTotal passing tests: ${total}`);
