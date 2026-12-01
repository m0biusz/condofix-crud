// Interface sem dependências externas; a API Spring é a única fonte de dados.
const state = {auth:null, section:"dashboard", page:0, query:"", filter:"all", lookups:{}, current:null, editing:null, deleting:null, sequence:0};
const names = {dashboard:"Visão geral",chamados:"Chamados",condominios:"Condomínios",unidades:"Unidades",usuarios:"Usuários",categorias:"Categorias"};
const singular = {chamados:"chamado",condominios:"condomínio",unidades:"unidade",usuarios:"usuário",categorias:"categoria"};
const icons = {chamados:"ticket",condominios:"building",unidades:"home",usuarios:"users",categorias:"tag"};
const status = {ABERTO:"Aberto",EM_ANALISE:"Em análise",EM_ATENDIMENTO:"Em atendimento",RESOLVIDO:"Resolvido",ENCERRADO:"Encerrado"};
const priority = {BAIXA:"Baixa",NORMAL:"Normal",ALTA:"Alta",URGENTE:"Urgente"};
const profile = {MORADOR:"Morador",SINDICO:"Síndico",MANUTENCAO:"Manutenção"};
const statuses = Object.keys(status);
const $ = (selector) => document.querySelector(selector);
const esc = (value) => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const icon = (name) => '<svg class="icon" aria-hidden="true"><use href="#i-' + name + '"></use></svg>';
const lookup = (type,id,field="nome") => (state.lookups[type] || []).find(x => Number(x.id) === Number(id))?.[field] || (id ? "#" + id : "—");
const unitLabel = id => {const x=(state.lookups.unidades||[]).find(v=>Number(v.id)===Number(id));return x ? x.bloco+" · "+x.numero : (id ? "#"+id : "—");};
let toastTimer;
function toast(message,error=false){const el=$("#toast");el.textContent=message;el.classList.toggle("error",error);el.hidden=false;clearTimeout(toastTimer);toastTimer=setTimeout(()=>el.hidden=true,4500);}
function errorMessage(data,statusCode){
  if(data && typeof data==="object"){
    if(Array.isArray(data.campos)) return data.campos.join(" · ");
    if(data.campos && typeof data.campos==="object") return Object.entries(data.campos).map(([k,v])=>k+": "+v).join(" · ");
    return data.detail || data.message || data.error || ("Erro HTTP "+statusCode);
  }
  return "Erro HTTP "+statusCode;
}
async function request(resource,options={},credential=state.auth){
  const headers={Accept:"application/json",Authorization:"Basic "+btoa(unescape(encodeURIComponent(credential.username+":"+credential.password)))};
  if(options.body) headers["Content-Type"]="application/json";
  let response;
  try {response=await fetch("/api/"+resource,{...options,headers:{...headers,...options.headers}});}
  catch {throw new Error("Não foi possível conectar à API. Verifique se a aplicação está em execução.");}
  if(response.status===401){
    if(credential===state.auth) logout("Sua sessão expirou. Entre novamente.");
    throw new Error("Usuário ou senha inválidos.");
  }
  if(!response.ok){let data;try{data=await response.json();}catch{}throw new Error(errorMessage(data,response.status));}
  if(response.status===204) return null;
  return response.json();
}
async function all(resource){
  let result=[],page=0;
  do {
    const data=await request(resource+"?size=100&page="+page+"&sort=id,asc");
    result.push(...data.content);
    if(data.last || page+1>=data.totalPages) break;
    page++;
  } while(page<100);
  return result;
}
async function refreshLookups(){
  const [condominios,unidades,usuarios,categorias]=await Promise.all(["condominios","unidades","usuarios","categorias"].map(all));
  state.lookups={condominios,unidades,usuarios,categorias};
}
function logout(message){
  state.auth=null;state.lookups={};state.current=null;
  $("#app-shell").hidden=true;$("#auth-screen").hidden=false;$("#login-password").value="";
  if(message){$("#login-error").textContent=message;$("#login-error").hidden=false;}
  $("#login-user").focus();
}
$("#login-form").addEventListener("submit",async event=>{
  event.preventDefault();
  const auth={username:$("#login-user").value.trim(),password:$("#login-password").value};
  const button=$("#login-button");button.disabled=true;button.textContent="Conectando...";
  $("#login-error").hidden=true;
  try {
    await request("condominios?size=1",{},auth);
    state.auth=auth;
    $("#auth-screen").hidden=true;$("#app-shell").hidden=false;
    await navigate("dashboard");
  } catch(error){
    if(!state.auth){$("#login-error").textContent=error.message;$("#login-error").hidden=false;}
    else toast(error.message,true);
  } finally {button.disabled=false;button.innerHTML='Acessar painel '+icon("arrow");}
});
$("#logout-button").addEventListener("click",()=>logout());
function closeMenu(){$("#sidebar").classList.remove("open");$("#sidebar-overlay").hidden=true;}
$("#menu-button").addEventListener("click",()=>{$("#sidebar").classList.add("open");$("#sidebar-overlay").hidden=false;});
$("#sidebar-overlay").addEventListener("click",closeMenu);
$("#main-nav").addEventListener("click",event=>{const button=event.target.closest("[data-section]");if(button) navigate(button.dataset.section);});
async function navigate(section){
  closeMenu();state.section=section;state.page=0;state.query="";state.filter="all";
  document.querySelectorAll(".nav-item").forEach(item=>item.classList.toggle("active",item.dataset.section===section));
  $("#breadcrumb").textContent=names[section];$("#page-title").textContent=names[section];
  $("#page-eyebrow").textContent=section==="dashboard"?"PAINEL DE CONTROLE":"GERENCIAMENTO";
  $("#page-subtitle").textContent=section==="dashboard"?"Acompanhe os cadastros e solicitações em um só lugar.":"Cadastre, consulte, edite e organize "+names[section].toLowerCase()+".";
  $("#heading-action").innerHTML=section==="dashboard"?"":'<button class="button button-primary" data-action="new">'+icon("plus")+" Novo "+singular[section]+"</button>";
  await render();
}
async function render(){
  const seq=++state.sequence,resource=state.section;
  $("#main-content").innerHTML='<div class="loading">Carregando dados...</div>';
  try {
    if(resource==="dashboard") await renderDashboard(seq);
    else await renderList(resource,seq);
  } catch(error){
    if(seq!==state.sequence || !state.auth) return;
    $("#main-content").innerHTML='<div class="error-panel">'+esc(error.message)+' <button class="button button-ghost" data-action="retry">Tentar novamente</button></div>';
  }
}
async function renderDashboard(seq){
  const resources=["condominios","unidades","usuarios","chamados"];
  const [counts,calls]=await Promise.all([Promise.all(resources.map(x=>request(x+"?size=1").then(d=>d.totalElements))),all("chamados")]);
  if(seq!==state.sequence) return;
  const cards=resources.map((res,i)=>'<div class="stat-card"><div class="stat-top"><span>'+names[res]+'</span><span class="stat-icon">'+icon(icons[res])+'</span></div><strong>'+counts[i]+'</strong><small>Registros cadastrados</small></div>').join("");
  const recent=calls.slice().sort((a,b)=>b.id-a.id).slice(0,5);
  const rows=recent.map(x=>'<tr><td><strong>'+esc(x.titulo)+'</strong><span class="subtext">#'+x.id+' · '+esc(x.localTexto)+'</span></td><td><span class="badge '+esc(x.status)+'">'+esc(status[x.status]||x.status)+'</span></td></tr>').join("");
  const statusRows=statuses.map(s=>'<div class="status-row"><span class="badge '+s+'">'+status[s]+'</span><strong>'+calls.filter(x=>x.status===s).length+'</strong></div>').join("");
  $("#main-content").innerHTML='<div class="welcome-card"><div><div class="eyebrow light">BEM-VINDO AO CONDOFIX</div><h2>Seu condomínio, sob controle.</h2><p>Registre solicitações, acompanhe o andamento e mantenha os cadastros sempre em dia.</p></div><button class="button" data-action="new-call">'+icon("plus")+' Abrir chamado</button></div><div class="stats-grid">'+cards+'</div><div class="dashboard-grid"><section class="panel"><div class="panel-head"><div><h2>Chamados recentes</h2><p>Últimas solicitações registradas</p></div><button class="text-link" data-action="calls">Ver todos →</button></div>'+(rows?'<div class="table-scroll"><table><thead><tr><th>Solicitação</th><th>Situação</th></tr></thead><tbody>'+rows+'</tbody></table></div>':empty("Nenhum chamado registrado","Abra o primeiro chamado para começar."))+'</section><section class="panel"><div class="panel-head"><div><h2>Panorama dos chamados</h2><p>Distribuição por situação</p></div></div><div class="status-list">'+statusRows+'</div></section></div>';
}
function columns(resource,row){
  const name=x=>'<strong>'+esc(x)+'</strong>';
  switch(resource){
    case "condominios":return [name(row.nome),esc(row.cnpj)];
    case "categorias":return [name(row.nome),esc(row.descricao||"—")];
    case "unidades":return [name(row.bloco+" · "+row.numero),esc(lookup("condominios",row.condominioId))];
    case "usuarios":return [name(row.nome)+'<span class="subtext">'+esc(row.email)+'</span>',esc(lookup("condominios",row.condominioId)),esc(unitLabel(row.unidadeId)),'<span class="badge">'+esc(profile[row.perfil]||row.perfil)+'</span>'];
    case "chamados":return [name(row.titulo)+'<span class="subtext">#'+row.id+' · '+esc(row.localTexto)+'</span>',esc(lookup("condominios",row.condominioId)),'<span class="badge '+esc(row.prioridade)+'">'+esc(priority[row.prioridade]||row.prioridade)+'</span>','<span class="badge '+esc(row.status)+'">'+esc(status[row.status]||row.status)+'</span>'];
  }
}
const headers={condominios:["Condomínio","CNPJ"],categorias:["Categoria","Descrição"],unidades:["Unidade","Condomínio"],usuarios:["Usuário","Condomínio","Unidade","Perfil"],chamados:["Chamado","Condomínio","Prioridade","Situação"]};
function empty(title,detail){return '<div class="empty"><span class="empty-symbol">'+icon("search")+'</span><h3>'+esc(title)+'</h3><p>'+esc(detail)+'</p></div>';}
function renderRows(){
  const resource=state.section,data=state.current;if(!data) return;
  const q=state.query.toLocaleLowerCase("pt-BR");
  const filtered=data.content.filter(row=>(state.filter==="all"||row.status===state.filter)&&(!q||Object.values(row).join(" ").toLocaleLowerCase("pt-BR").includes(q)||columns(resource,row).join(" ").toLocaleLowerCase("pt-BR").includes(q)));
  const head=headers[resource].map(h=>"<th>"+h+"</th>").join("");
  const rows=filtered.map(row=>'<tr>'+columns(resource,row).map(cell=>"<td>"+cell+"</td>").join("")+'<td class="row-actions"><button data-action="edit" data-id="'+row.id+'" aria-label="Editar '+singular[resource]+' '+row.id+'">Editar</button><button class="delete" data-action="delete" data-id="'+row.id+'" aria-label="Excluir '+singular[resource]+' '+row.id+'">Excluir</button></td></tr>').join("");
  $("#list-table").innerHTML=filtered.length?'<div class="table-scroll"><table><thead><tr>'+head+'<th class="row-actions">Ações</th></tr></thead><tbody>'+rows+'</tbody></table></div>':empty(data.totalElements?"Nenhum resultado nesta página":"Nenhum registro ainda",data.totalElements?"Altere a busca ou navegue pelas páginas.":"Use o botão acima para criar o primeiro cadastro.");
  $("#list-count").textContent=data.totalElements+" registro"+(data.totalElements===1?"":"s")+" no total";
  $("#page-number").textContent="Página "+(state.page+1)+" de "+Math.max(1,data.totalPages);
  $("#prev-page").disabled=state.page===0;
  $("#next-page").disabled=!!data.last;
}
async function renderList(resource,seq){
  if(!Object.keys(state.lookups).length) await refreshLookups();
  const data=await request(resource+"?page="+state.page+"&size=10&sort=id,desc");
  if(seq!==state.sequence) return;
  state.current=data;
  $("#main-content").innerHTML='<section class="panel"><div class="panel-head"><div><h2>Lista de '+names[resource].toLowerCase()+'</h2><p>Gerencie os registros desta seção</p></div></div><div class="table-toolbar"><div class="search-wrap">'+icon("search")+'<input id="list-search" class="search-input" type="search" aria-label="Buscar na página atual" placeholder="Buscar nesta página..." value="'+esc(state.query)+'"></div>'+(resource==="chamados"?'<select id="list-filter" class="filter-select" aria-label="Filtrar situação"><option value="all">Todas as situações</option>'+statuses.map(s=>'<option value="'+s+'" '+(state.filter===s?"selected":"")+'>'+status[s]+'</option>').join("")+'</select>':"")+'</div><div id="list-table"></div><div class="table-footer"><span id="list-count"></span><div class="pagination"><button id="prev-page">Anterior</button><span id="page-number"></span><button id="next-page">Próxima</button></div></div></section>';
  renderRows();
}
$("#heading-action").addEventListener("click",event=>{if(event.target.closest('[data-action="new"]')) openForm(state.section);});
$("#main-content").addEventListener("click",event=>{
  const action=event.target.closest("[data-action]")?.dataset.action;
  if(action==="new-call") openForm("chamados");
  if(action==="calls") navigate("chamados");
  if(action==="retry") render();
  if(action==="edit"||action==="delete"){
    const row=state.current?.content.find(x=>String(x.id)===event.target.closest("[data-id]").dataset.id);
    if(row) action==="edit"?openForm(state.section,row):openDelete(row);
  }
  if(event.target.id==="prev-page"&&state.page>0){state.page--;render();}
  if(event.target.id==="next-page"&&!state.current?.last){state.page++;render();}
});
$("#main-content").addEventListener("input",event=>{if(event.target.id==="list-search"){state.query=event.target.value;renderRows();}});
$("#main-content").addEventListener("change",event=>{if(event.target.id==="list-filter"){state.filter=event.target.value;renderRows();}});
function field(label,name,value="",opts={}){
  const attrs='name="'+name+'" id="field-'+name+'" '+(opts.required?"required ":"")+(opts.max?'maxlength="'+opts.max+'" ':"")+(opts.disabled?"disabled ":"");
  const control=opts.options?'<select '+attrs+'><option value="">'+(opts.required?"Selecione...":"Nenhum / não informado")+'</option>'+opts.options.map(([v,t])=>'<option value="'+esc(v)+'" '+(String(value??"")===String(v)?"selected":"")+'>'+esc(t)+'</option>').join("")+'</select>':opts.multiline?'<textarea '+attrs+'>'+esc(value)+'</textarea>':'<input '+attrs+'type="'+(opts.type||"text")+'" value="'+esc(value)+'" '+(opts.pattern?'pattern="'+opts.pattern+'" ':"")+'>';
  return '<div class="field '+(opts.full?"full":"")+'"><label for="field-'+name+'">'+esc(label)+(opts.required?" *":"")+'</label>'+control+(opts.hint?'<small>'+esc(opts.hint)+'</small>':"")+'</div>';
}
const optionList=(items,labelFn)=>items.map(x=>[x.id,labelFn(x)]);
function fieldsFor(resource,row){
  const condo=optionList(state.lookups.condominios||[],x=>x.nome);
  const units=optionList(state.lookups.unidades||[],x=>x.bloco+" · "+x.numero);
  const users=optionList(state.lookups.usuarios||[],x=>x.nome+" · "+(profile[x.perfil]||x.perfil));
  const cats=optionList(state.lookups.categorias||[],x=>x.nome);
  const selection=(label,name,options,required=false,disabled=false)=>field(label,name,row?.[name],{options,required,disabled});
  if(resource==="condominios") return field("Nome do condomínio","nome",row?.nome,{required:true,max:120,full:true})+field("CNPJ (14 dígitos)","cnpj",row?.cnpj,{required:true,pattern:"[0-9]{14}",max:14,hint:"Digite somente os números, sem pontuação."});
  if(resource==="categorias") return field("Nome da categoria","nome",row?.nome,{required:true,max:80,full:true})+field("Descrição","descricao",row?.descricao,{max:255,full:true,multiline:true});
  if(resource==="unidades") return selection("Condomínio","condominioId",condo,true,!!row)+field("Bloco","bloco",row?.bloco,{required:true,max:30})+field("Número","numero",row?.numero,{required:true,max:20});
  if(resource==="usuarios") return selection("Condomínio","condominioId",condo,true,!!row)+selection("Unidade (opcional)","unidadeId",units)+field("Nome completo","nome",row?.nome,{required:true,max:120})+field("E-mail","email",row?.email,{required:true,max:180,type:"email"})+selection("Perfil","perfil",Object.entries(profile),true);
  if(resource==="chamados"){
    let output="";
    if(!row) output+=selection("Condomínio","condominioId",condo,true);
    output+=selection("Categoria","categoriaId",cats,true);
    if(!row) output+=selection("Autor","autorId",users,true);
    output+=selection("Unidade (opcional)","unidadeId",units);
    output+=field("Título","titulo",row?.titulo,{required:true,max:150,full:true});
    output+=field("Descrição","descricao",row?.descricao,{required:true,max:2000,full:true,multiline:true});
    output+=field("Local da ocorrência","localTexto",row?.localTexto,{required:true,max:180,full:true});
    output+=selection("Prioridade sugerida","prioridadeSugerida",Object.entries(priority),!!row);
    if(row){
      output+=selection("Prioridade definida","prioridade",Object.entries(priority),true);
      output+=selection("Situação","status",statuses.slice(statuses.indexOf(row.status),statuses.indexOf(row.status)+2).map(s=>[s,status[s]]),true);
      output+=selection("Visibilidade","visibilidade",[["PRIVADO","Privado"],["PUBLICO","Público"]],true);
      output+=selection("Responsável (manutenção)","responsavelId",users);
    }
    return output;
  }
}
function updateDependent(){
  const form=$("#entity-form"),resource=state.editing?.resource;
  const condoId=Number(form.elements.condominioId?.value||state.editing?.row?.condominioId);
  for(const [name,kind] of [["unidadeId","unidades"],["autorId","usuarios"],["responsavelId","usuarios"]]){
    const select=form.elements[name];if(!select) continue;
    const old=select.value;
    const list=(state.lookups[kind]||[]).filter(x=>Number(x.condominioId)===condoId&&(name!=="responsavelId"||x.perfil==="MANUTENCAO"));
    select.innerHTML='<option value="">'+(select.required?"Selecione...":"Nenhum / não informado")+'</option>'+list.map(x=>'<option value="'+x.id+'">'+esc(kind==="unidades"?x.bloco+" · "+x.numero:x.nome+" · "+profile[x.perfil])+'</option>').join("");
    if(list.some(x=>String(x.id)===old)) select.value=old;
  }
}
async function openForm(resource,row=null){
  try{
    if(!Object.keys(state.lookups).length) await refreshLookups();
    state.editing={resource,row};
    $("#form-title").textContent=(row?"Editar ":"Novo ")+singular[resource];
    $("#form-subtitle").textContent=row?"Atualize as informações deste registro.":"Preencha os dados para incluir um registro.";
    $("#form-fields").innerHTML=fieldsFor(resource,row);
    $("#form-error").hidden=true;
    updateDependent();
    $("#form-dialog").showModal();
    $("#form-fields input:not(:disabled),#form-fields select:not(:disabled)")?.focus();
  }catch(error){toast(error.message,true);}
}
$("#entity-form").addEventListener("change",event=>{if(event.target.name==="condominioId") updateDependent();});
function payloadFor(resource,row,form){
  const get=name=>form.elements[name]?.value.trim()||null;
  const id=name=>get(name)?Number(get(name)):null;
  if(resource==="condominios")return {nome:get("nome"),cnpj:get("cnpj")};
  if(resource==="categorias")return {nome:get("nome"),descricao:get("descricao")};
  if(resource==="unidades")return {condominioId:row?.condominioId||id("condominioId"),bloco:get("bloco"),numero:get("numero")};
  if(resource==="usuarios")return {condominioId:row?.condominioId||id("condominioId"),unidadeId:id("unidadeId"),nome:get("nome"),email:get("email"),perfil:get("perfil")};
  const common={categoriaId:id("categoriaId"),unidadeId:id("unidadeId"),titulo:get("titulo"),descricao:get("descricao"),localTexto:get("localTexto"),prioridadeSugerida:get("prioridadeSugerida")};
  return row?{...common,responsavelId:id("responsavelId"),prioridade:get("prioridade"),status:get("status"),visibilidade:get("visibilidade")}:{...common,condominioId:id("condominioId"),autorId:id("autorId")};
}
$("#entity-form").addEventListener("submit",async event=>{
  event.preventDefault();
  const form=event.currentTarget,button=$("#save-button");
  if(!form.reportValidity()) return;
  const {resource,row}=state.editing,payload=payloadFor(resource,row,form);
  $("#form-error").hidden=true;button.disabled=true;button.textContent="Salvando...";
  try{
    await request(resource+(row?"/"+row.id:""),{method:row?"PUT":"POST",body:JSON.stringify(payload)});
    $("#form-dialog").close();toast(row?"Registro atualizado com sucesso.":"Registro criado com sucesso.");
    state.lookups={};await render();
  }catch(error){$("#form-error").textContent=error.message;$("#form-error").hidden=false;}
  finally{button.disabled=false;button.textContent="Salvar";}
});
document.querySelectorAll("[data-close-form]").forEach(button=>button.addEventListener("click",()=>$("#form-dialog").close()));
$("#cancel-delete").addEventListener("click",()=>$("#confirm-dialog").close());
function openDelete(row){
  state.deleting={resource:state.section,row};
  $("#confirm-text").textContent="Esta ação remove "+singular[state.section]+" #"+row.id+" permanentemente. Registros vinculados podem impedir a exclusão.";
  $("#confirm-dialog").showModal();
}
$("#confirm-delete").addEventListener("click",async()=>{
  const {resource,row}=state.deleting,button=$("#confirm-delete");
  button.disabled=true;button.textContent="Excluindo...";
  try{
    await request(resource+"/"+row.id,{method:"DELETE"});
    $("#confirm-dialog").close();toast("Registro excluído com sucesso.");
    state.lookups={};
    if(state.current?.content.length===1&&state.page>0)state.page--;
    await render();
  }catch(error){$("#confirm-dialog").close();toast(error.message,true);}
  finally{button.disabled=false;button.textContent="Excluir registro";}
});
