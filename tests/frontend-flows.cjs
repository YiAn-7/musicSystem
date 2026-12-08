const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const vm=require('node:vm');
function load(file,names,bindings={}) {
  let source=fs.readFileSync(file,'utf8').replace(/import[\s\S]*?from\s*["'][^"']+["'];?/g,'').replace(/export (const|function) /g,'$1 ');
  source+='\nthis.result={'+names.join(',')+'};';
  const context={console,ElMessage:()=>{},...bindings};
  vm.runInNewContext(source,context,{filename:file});
  return context.result;
}
const actions='i-music/i-music/src/store/actions.js';
test('profile update sends the email field expected by backend',()=>{
  let sent;
  const api=load('i-music/i-music/src/api/mine.js',['settingUserInfo'],{request:config=>{sent=config;}});
  api.settingUserInfo('listener','listener@example.com','13800000000','hello');
  assert.equal(sent.data.email,'listener@example.com');
});
test('remove song dispatch awaits the API before refreshing its list',async()=>{
  let complete;
  const api=()=>new Promise(resolve=>{complete=()=>resolve({code:20,message:'ok'});});
  const {deleteSong}=load(actions,['deleteSong'],{deleteMusic:api});
  const promise=deleteSong({}, {songId:1,listId:2});
  assert.equal(typeof promise?.then,'function');
  complete(); await promise;
});
test('create songlist exposes the server result to its dialog',async()=>{
  const {createMusicList}=load(actions,['createMusicList'],{createSongList:()=>Promise.resolve({code:20,message:'ok'})});
  const result=await createMusicList({}, {name:'test'});
  assert.equal(result?.code,20);
});
test('failed collection reports business error without ReferenceError',async()=>{
  const {collectMusicList}=load(actions,['collectMusicList'],{collectSongList:()=>Promise.resolve({code:50,message:'already collected'})});
  const result=await collectMusicList({},1);
  assert.equal(result?.code,50);
});
test('random play keeps the selected music by musicId',()=>{
  const commits={};
  const {selectPlay}=load(actions,['selectPlay'],{types:new Proxy({}, {get:(_,key)=>key}),playMode:{random:2},shuffle:list=>[...list].reverse()});
  selectPlay({commit:(key,value)=>{commits[key]=value},state:{mode:2}},{list:[{musicId:1},{musicId:2}],index:0});
  assert.equal(commits.SET_CURRENT_INDEX,1);
});
