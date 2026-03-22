import{o as E,p as k,x as y,E as V,q as b,A as T,B as h,y as x}from"./element-plus-D_uEJVmU.js";import{m as C}from"./marked-JKvyS0Pp.js";import{_ as M}from"./index-llBGJGpu.js";import{O as g,S as B,U as t,V as o,W as l,a2 as r,r as p,f as z}from"./@vue-Cdz1TlsQ.js";import"./lodash-es-BlsSzObT.js";import"./@vueuse-CsOpqub7.js";import"./@element-plus-MeOsfIYV.js";import"./async-validator-CFA_igpM.js";import"./@popperjs-C5az9QE8.js";import"./@ctrl-C4Rzlq_k.js";import"./dayjs-DmgMV7iw.js";import"./memoize-one-BdPwpGay.js";import"./normalize-wheel-es-BQoi3Ox2.js";import"./@floating-ui-DCXYYTka.js";const I={class:"editor"},N={class:"card-header"},D=["innerHTML"],H={class:"card-header"},L={__name:"EditorView",setup(U){const s=p(`# 欢迎使用 Markdown 编辑器

这是一个简单的 Markdown 编辑器和预览示例。

## 功能特性

- **实时预览**
- *斜体文本*
- ~~删除线~~

## 代码示例

\`\`\`javascript
const hello = 'world'
console.log(hello)
\`\`\`

## 列表

1. 第一项
2. 第二项
3. 第三项

> 这是一段引用文本
`),u=z(()=>C(s.value)),m=p([{id:1,title:"Vue3 入门指南",author:"张三",updateTime:"2024-01-15 14:30"},{id:2,title:"Vite 配置详解",author:"李四",updateTime:"2024-01-14 10:20"},{id:3,title:"Pinia 状态管理",author:"王五",updateTime:"2024-01-13 16:45"}]),_=()=>{x.success("文档保存成功！")};return(j,e)=>{const n=V,c=y,d=k,i=E,f=b,a=h,w=T;return g(),B("div",I,[t(f,{gutter:20},{default:o(()=>[t(i,{span:12},{default:o(()=>[t(d,null,{header:o(()=>[l("div",N,[e[2]||(e[2]=l("span",null,"Markdown 编辑器",-1)),t(n,{type:"primary",onClick:_},{default:o(()=>[...e[1]||(e[1]=[r("保存",-1)])]),_:1})])]),default:o(()=>[t(c,{modelValue:s.value,"onUpdate:modelValue":e[0]||(e[0]=v=>s.value=v),type:"textarea",rows:20,placeholder:"请输入 Markdown 内容..."},null,8,["modelValue"])]),_:1})]),_:1}),t(i,{span:12},{default:o(()=>[t(d,null,{header:o(()=>[...e[3]||(e[3]=[l("div",{class:"card-header"},[l("span",null,"预览")],-1)])]),default:o(()=>[l("div",{class:"preview",innerHTML:u.value},null,8,D)]),_:1})]),_:1})]),_:1}),t(d,{style:{"margin-top":"20px"}},{header:o(()=>[l("div",H,[e[5]||(e[5]=l("span",null,"文档列表",-1)),t(n,{type:"primary",size:"small"},{default:o(()=>[...e[4]||(e[4]=[r("新建文档",-1)])]),_:1})])]),default:o(()=>[t(w,{data:m.value,style:{width:"100%"}},{default:o(()=>[t(a,{prop:"id",label:"ID",width:"80"}),t(a,{prop:"title",label:"标题"}),t(a,{prop:"author",label:"作者",width:"120"}),t(a,{prop:"updateTime",label:"更新时间",width:"180"}),t(a,{label:"操作",width:"200"},{default:o(()=>[t(n,{type:"primary",link:"",size:"small"},{default:o(()=>[...e[6]||(e[6]=[r("编辑",-1)])]),_:1}),t(n,{type:"danger",link:"",size:"small"},{default:o(()=>[...e[7]||(e[7]=[r("删除",-1)])]),_:1})]),_:1})]),_:1},8,["data"])]),_:1})])}}},Z=M(L,[["__scopeId","data-v-3f7d2135"]]);export{Z as default};
