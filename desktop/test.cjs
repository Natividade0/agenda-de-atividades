const fs=require('node:fs'), vm=require('node:vm'), assert=require('node:assert/strict'), crypto=require('node:crypto');
const html=fs.readFileSync('desktop/agenda.html','utf8');
const script=html.match(/<script>([\s\S]*?)<\/script>/)[1].replace(/login\(\);\s*$/,'');
const ctx=vm.createContext({crypto:crypto.webcrypto,TextEncoder,TextDecoder,Uint8Array,Date,Intl,console,assert,Buffer,cryptoNode:crypto,document:{querySelector:()=>({}),addEventListener:()=>{},documentElement:{dataset:{}}},window:{addEventListener:()=>{}},localStorage:{getItem:()=>null},setTimeout,clearTimeout});
const code=String.raw`(async()=>{
 let pass='BackupSeguro!123', d=today(), old='2000-01-01';
 let state={version:1,pa:['Matriz','Guariba','Jaboticabal','Pradópolis','Dumont','Taquaritinga','Matão','Lençóis Paulista'].map((nome,i)=>({id:i+1,nome,ativo:1})),tarefa:[{id:1,pa:1,descricao:'Atividade nova',obs:'',dia:d,original:d,status:0,atraso:0,excecao:0,conclusao:null,excluida:0},{id:2,pa:2,descricao:'Atividade antiga',obs:'Observação',dia:old,original:old,status:0,atraso:0,excecao:0,conclusao:null,excluida:0}],historico:[]};
 let bytes=await encrypt(state,pass);let recovered=await decrypt(bytes,pass);assert.equal(JSON.stringify(recovered),JSON.stringify(state));await assert.rejects(()=>decrypt(bytes,'SenhaErrada!123'));
 let tampered=bytes.slice();tampered[tampered.length-1]^=1;await assert.rejects(()=>decrypt(tampered,pass));
 let salt=bytes.slice(7,23),iv=bytes.slice(23,35),ct=bytes.slice(35,-16),tag=bytes.slice(-16);
 let independent=cryptoNode.pbkdf2Sync(pass,salt,600000,32,'sha256');let decipher=cryptoNode.createDecipheriv('aes-256-gcm',independent,iv);decipher.setAAD(Buffer.from(MAGIC));decipher.setAuthTag(tag);assert.equal(Buffer.concat([decipher.update(ct),decipher.final()]).toString('utf8'),JSON.stringify(state));
 let cipher=cryptoNode.createCipheriv('aes-256-gcm',independent,iv);cipher.setAAD(Buffer.from(MAGIC));let payload=Buffer.concat([cipher.update(JSON.stringify(state),'utf8'),cipher.final(),cipher.getAuthTag()]);let fromIndependent=Buffer.concat([Buffer.from(MAGIC),Buffer.from(salt),Buffer.from(iv),payload]);assert.equal(JSON.stringify(await decrypt(fromIndependent,pass)),JSON.stringify(state));
 data=recovered;assert.equal(list({pa:'0'}).length,2);assert.equal(list({pa:'2'}).length,1);assert.equal(list({q:'observação'}).length,1);assert.equal(overdue(),true);assert.equal(overdue(),false);assert.equal(data.historico.length,1);assert.equal(counts(list())[3],1);assert.equal(list({start:d,end:d}).length,1);
 console.log('DESKTOP_TESTS_OK: criptografia interoperável, senha incorreta, adulteração, filtros, atraso e totais');
})()`;
vm.runInContext(script+'\n'+code,ctx).catch(e=>{console.error(e);process.exitCode=1});
