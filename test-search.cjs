// Exercise the exported demo's real search functions without a package install.
const fs = require('node:fs');
const assert = require('node:assert/strict');
const vm = require('node:vm');
const page = fs.readFileSync('site/index.html','utf8');
const rows = JSON.parse(fs.readFileSync('site/recipes.json','utf8'));
assert(page.includes('const offline=true;'));
const script = page.split('<script>')[1].split('</script>')[0];
new vm.Script(script);
const context = {};
vm.runInNewContext(script.slice(script.indexOf('const translations='),script.indexOf('let bn='))+
  'this.steps=instructions;this.labels=translations;',context);
const {words,rank,steps,labels}=context;
for(const r of rows){
  assert(steps[r.name] && labels[r.name], 'Missing Bangla text: '+r.name);
  assert(r.kcal>0 && r.minutes>0 && r.protein>0);
  assert(rank(rows,words(r.ingredients),'',0).some(m=>m.name===r.name && m.percent===100));
}
assert.equal(rank(rows,words('ডিম,পেঁয়াজ,টমেটো,তেল'),'vegetarian',0)[0].name,'Tomato omelette');
assert.equal(rank(rows,words('banana, yogurt'),'vegan',0).length,0);
assert.equal(rank(rows,words('eggs, egg, onion, tomatoes'),'',1)[0].missing.join(','),'oil');
assert.equal(rank(rows,words('salt, water'),'',0).length,rows.length);
assert.equal(rank(rows,words('unknown'),'',2).length,0);
console.log('Demo checks passed for '+rows.length+' recipes');
