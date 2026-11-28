let authorization='';
export function logout(){authorization='';window.dispatchEvent(new Event('accesschange'));}
export function authenticated(){return !!authorization;}
export async function request(path,{method='GET',body,auth=authorization}={}){
 const controller=new AbortController(),timer=setTimeout(()=>controller.abort(),60000);
 try{
 const response=await fetch(path,{method,credentials:'omit',signal:controller.signal,headers:{'X-Requested-With':'XMLHttpRequest',Accept:'application/json',...(body?{'Content-Type':'application/json'}:{}),...(auth?{Authorization:auth}:{})},...(body?{body:JSON.stringify(body)}:{})});
 const data=await response.json().catch(()=>({}));
 if(!response.ok){if(response.status===401)logout();throw new Error(response.status===401?'Credenciales no válidas. Inicie el acceso administrativo.':response.status===403?'Acceso denegado. Revise su autorización.':(data.mensaje||'No se pudo completar la solicitud.')+(data.detalles?.length?' '+data.detalles.join(' · '):''));}
 return data;
 }catch(error){if(error.name==='AbortError')throw new Error('La solicitud tard? demasiado. Consulte el historial antes de reenviar una operación.');if(error instanceof TypeError)throw new Error('No se pudo conectar. Si estaba confirmando, consulte el historial antes de reenviar.');throw error;}finally{clearTimeout(timer);}
}
export async function login(user,password){const bytes=new TextEncoder().encode(user+':'+password);const candidate='Basic '+btoa(Array.from(bytes,b=>String.fromCharCode(b)).join(''));await request('/api/acceso',{auth:candidate});authorization=candidate;}
export const get=resource=>request('/api/'+resource);
export const post=(resource,body)=>request('/api/'+resource,{method:'POST',body});
