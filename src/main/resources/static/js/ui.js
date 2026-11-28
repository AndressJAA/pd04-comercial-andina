export const esc=value=>String(value??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
export const money=value=>new Intl.NumberFormat('es-PE',{style:'currency',currency:'PEN'}).format(value??0);
export const qty=value=>new Intl.NumberFormat('es-PE',{maximumFractionDigits:6}).format(value??0);
export const cost=value=>new Intl.NumberFormat('es-PE',{minimumFractionDigits:2,maximumFractionDigits:12}).format(value??0);
const paths={resumen:'M3 13h7v8H3zM14 3h7v18h-7zM3 3h7v6H3z',productos:'M3 7 12 2l9 5v10l-9 5-9-5zM3 7l9 5 9-5M12 12v10',proveedores:'M2 6h13v12H2zM15 10h4l3 4v4h-7M5 18v3M18 18v3',clientes:'M8 8a4 4 0 1 0 8 0 4 4 0 1 0-8 0M4 22v-3a8 8 0 0 1 16 0v3',compras:'M4 4h16v16H4zM12 7v10M8 13l4 4 4-4',ventas:'M4 4h16v16H4zM12 17V7M8 11l4-4 4 4',inventario:'M3 9l9-6 9 6v12H3zM8 21V11h8v10M8 16h8',kardex:'M5 3h14v18H5zM8 7h8M8 11h8M8 15h8',docs:'M4 3h12l4 4v14H4zM8 11h8M8 15h8'};
export const icon=(name='docs')=>'<svg class="ico" viewBox="0 0 24 24" aria-hidden="true"><path d="'+paths[name]+'"/></svg>';
export function heading(title,description='',action=''){return '<div class="page-head"><div><h1>'+esc(title)+'</h1><p class="description">'+esc(description)+'</p></div><div class="actions">'+action+'</div></div>';}
export function table(headers,rows){return '<div class="table-scroll"><table><thead><tr>'+headers.map(h=>'<th>'+esc(h)+'</th>').join('')+'</tr></thead><tbody>'+rows.join('')+'</tbody></table></div>'+(rows.length?'':'<div class="empty">No hay registros para mostrar.</div>');}
export const cell=(v,num=false)=>'<td'+(num?' class="num"':'')+'>'+v+'</td>';
export const row=cells=>'<tr>'+cells.join('')+'</tr>';
export const option=(id,name)=>'<option value="'+esc(id)+'">'+esc(name)+'</option>';
export function toast(text){const el=document.querySelector('#toast');el.textContent=text;setTimeout(()=>el.textContent='',5000);}
export function errorBox(error,element){element.innerHTML='<div class="error" role="alert">'+esc(error.message)+'</div>';}
export function modal(title,body){const d=document.querySelector('#dialog');d.innerHTML='<h2 id="dialog-title">'+esc(title)+'</h2>'+body;d.showModal();return d;}
export function csv(name,headers,rows){const safe=v=>{let s=String(v??'');if(/^[=+@-]/.test(s))s="'"+s;return '"'+s.replaceAll('"','""')+'"';};const blob=new Blob(['\ufeff'+[headers,...rows].map(r=>r.map(safe).join(';')).join('\r\n')],{type:'text/csv;charset=utf-8'});const url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=name+'.csv';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}
export function field(label,name,type='text',extra=''){return '<label>'+label+'<input name="'+name+'" type="'+type+'" required '+extra+'></label>';}
