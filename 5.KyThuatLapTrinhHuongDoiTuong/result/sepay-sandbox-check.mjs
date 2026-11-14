import fs from 'node:fs/promises';
import crypto from 'node:crypto';
const config = await fs.readFile('app_backend/src/main/resources/application.yml', 'utf8');
const password = config.match(/    password: '([^']+)'/g).at(-1).match(/'([^']+)'/)[1];
const base = 'https://sporthub.ducanhdev2k.dpdns.org';
const sessions = {};
async function api(path, {who='customer', method='GET', body}={}) {
  const s = sessions[who] ??= {cookie:'',token:''};
  const r = await fetch(base+path, {method, headers:{'Content-Type':'application/json', Cookie:s.cookie, ...(s.token?{'X-CSRF-TOKEN':s.token}:{})}, body:body?JSON.stringify(body):undefined});
  const cookie = r.headers.getSetCookie().find(x=>x.startsWith('JSESSIONID='));
  if(cookie) s.cookie=cookie.split(';')[0];
  const text=await r.text(); let data; try{data=JSON.parse(text)}catch{data=text.slice(0,200)}
  if(!r.ok) throw Error(JSON.stringify({path,status:r.status,data}));
  return data;
}
const mode=process.argv[2]??'inspect';
const account = mode === 'checkin' ? 'admin' : 'customer';
for(const who of [account]) {
  sessions[who] ??= {cookie:'',token:''};
  sessions[who].token=(await api('/api/auth/csrf',{who})).token;
  const login=await api('/api/auth/login',{who,method:'POST',body:{email:process.env['SPORTHUB_'+who.toUpperCase()+'_EMAIL']??who+'@sporthub.local',password:process.env['SPORTHUB_'+who.toUpperCase()+'_PASSWORD']??password}});
  sessions[who].token=(await api('/api/auth/csrf',{who})).token;
  console.log(JSON.stringify({account:who,id:login.id,role:login.role}));
}
if(mode==='inspect') {
  console.log(JSON.stringify({courts:await api('/api/courts'),bookings:await api('/api/bookings/mine')}));
} else if(mode==='create') {
  const booking=await api('/api/bookings',{method:'POST',body:{courtId:process.argv[3],startsAt:process.argv[4],rentalItems:[],requestKey:crypto.randomUUID()}});
  console.log(JSON.stringify({created:booking}));
} else if(mode==='checkin') {
  console.log(JSON.stringify(await api('/api/admin/bookings/'+process.argv[3]+'/check-in',{who:'admin',method:'POST'})));
} else if(mode==='checkout') {
  const checkout=await api('/api/bookings/'+process.argv[3]+'/sepay',{method:'POST'});
  console.log(JSON.stringify({action:checkout.action,invoice:checkout.fields.order_invoice_number,amount:checkout.fields.order_amount}));
} else if(mode==='verify') {
  console.log(JSON.stringify(await api('/api/bookings/'+process.argv[3])));
}
