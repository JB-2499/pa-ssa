#!/usr/bin/env bash

BASE="${BASE:-http://localhost:8080}"
S=$RANDOM
OK=0; FAIL=0

TOKEN=""

req() {
  local esperado="$1" metodo="$2" caminho="$3" corpo="$4" resp
  local args=(-s -w $'\n%{http_code}' -X "$metodo" "$BASE$caminho" -H 'Content-Type: application/json')
  [ -n "$TOKEN" ] && args+=(-H "Authorization: Bearer $TOKEN")
  [ -n "$corpo" ] && args+=(-d "$corpo")
  resp=$(curl "${args[@]}")
  CODE="${resp##*$'\n'}"; BODY="${resp%$'\n'*}"
  if [ "$CODE" = "$esperado" ]; then OK=$((OK+1)); m="✅"; else FAIL=$((FAIL+1)); m="❌ (esperado $esperado)"; fi
  printf '%s %-6s %-48s -> %s\n' "$m" "$metodo" "$caminho" "$CODE"
  [ "$CODE" != "$esperado" ] && echo "     $BODY" | cut -c1-300
}
id() { echo "$BODY" | python3 -c 'import sys,json; print(json.load(sys.stdin).get("id",""))' 2>/dev/null; }
tk() { echo "$BODY" | python3 -c 'import sys,json; print(json.load(sys.stdin).get("token",""))' 2>/dev/null; }
sem_token() { local t="$TOKEN"; TOKEN=""; "$@"; TOKEN="$t"; }
token_ruim() { local t="$TOKEN"; TOKEN="abc.def.ghi"; "$@"; TOKEN="$t"; }
como_admin() { local t="$TOKEN"; TOKEN="$TOKEN_ADMIN"; "$@"; TOKEN="$t"; }

# Escrita de conteúdo (área, disciplina, tópico, prova, questão, alternativa) exige ADMIN.
# O admin é criado na subida da API com ADMIN_EMAIL/ADMIN_SENHA (do .env). Passe os mesmos aqui.
if [ -z "$ADMIN_EMAIL" ] || [ -z "$ADMIN_SENHA" ]; then
  echo "Defina ADMIN_EMAIL e ADMIN_SENHA (os mesmos do .env da API). Evite aspas e barra invertida na senha."
  echo "Exemplo: ADMIN_EMAIL=admin@passa.com ADMIN_SENHA=senha123 ./testar-api.sh"
  exit 1
fi

questao() {
  req 201 POST /api/questoes '{"numero":'$1',"enunciado":"Questão '$1' de teste","letraCorreta":"B","provaId":'$2',"topicoId":'$3',"alternativas":[{"letra":"A","texto":"opção A"},{"letra":"B","texto":"opção B"},{"letra":"C","texto":"opção C"},{"letra":"D","texto":"opção D"}]}'
}

echo "############ FASE 1: POVOAR A BASE ############"
echo "== Usuário (cadastro é público) =="
req 201 POST /api/usuarios '{"nomeUsuario":"aluno'$S'","email":"aluno'$S'@teste.com","senha":"123456","dataNascimento":"2008-05-10","escola":"Escola Teste","serie":"3ª Série"}'
U=$(id)

echo "== Login =="
req 401 POST /api/auth/login '{"email":"aluno'$S'@teste.com","senha":"senhaerrada"}'
req 401 POST /api/auth/login '{"email":"naoexiste'$S'@teste.com","senha":"123456"}'
req 400 POST /api/auth/login '{"email":"invalido","senha":""}'
req 200 POST /api/auth/login '{"email":"aluno'$S'@teste.com","senha":"123456"}'; TOKEN=$(tk)
echo "== Login do admin =="
req 200 POST /api/auth/login '{"email":"'$ADMIN_EMAIL'","senha":"'$ADMIN_SENHA'"}'; TOKEN_ADMIN=$(tk)
if [ -z "$TOKEN_ADMIN" ]; then echo "Sem token de admin: confira ADMIN_EMAIL/ADMIN_SENHA e se a API subiu com eles no .env."; exit 1; fi

echo "== Área > Disciplina > Tópico (só admin escreve) =="
como_admin req 201 POST /api/areas '{"nome":"Exatas '$S'"}';                        A=$(id)
como_admin req 201 POST /api/disciplinas '{"nome":"Matemática","areaId":'$A'}';     D=$(id)
como_admin req 201 POST /api/topicos '{"nome":"Funções","disciplinaId":'$D'}';      T=$(id)
echo "== Prova > Questões (com alternativas) =="
como_admin req 201 POST /api/provas '{"ano":2025,"serie":"TERCEIRA_SERIE","tempoMinutos":120}'; P=$(id)
como_admin questao 1 $P $T; Q1=$(id)
como_admin questao 2 $P $T; Q2=$(id)
como_admin questao 3 $P $T; Q3=$(id)
echo "Base criada: usuario=$U area=$A disciplina=$D topico=$T prova=$P questoes=$Q1,$Q2,$Q3"

echo; echo "############ FASE 2: TESTAR ############"
echo "== Segurança: acesso sem permissão =="
sem_token   req 401 GET  /api/usuarios
sem_token   req 401 GET  /api/questoes
sem_token   req 401 POST /api/areas '{"nome":"x"}'
token_ruim  req 401 GET  /api/usuarios

echo "== Autorização por papel: ALUNO não escreve conteúdo (403) =="
req 403 POST   /api/areas '{"nome":"aluno tentando criar"}'
req 403 PUT    /api/areas/$A '{"nome":"aluno tentando editar"}'
req 403 DELETE /api/areas/$A
req 403 POST   /api/disciplinas '{"nome":"x","areaId":'$A'}'
req 403 PUT    /api/topicos/$T '{"nome":"x","disciplinaId":'$D'}'
req 403 POST   /api/provas '{"ano":2025,"serie":"TERCEIRA_SERIE","tempoMinutos":120}'
req 403 DELETE /api/provas/$P
req 403 POST   /api/questoes '{"numero":9,"enunciado":"x","letraCorreta":"A","provaId":'$P',"topicoId":'$T'}'
req 403 DELETE /api/questoes/$Q1
req 403 POST   /api/alternativas '{"id":'$Q1',"letra":"E","texto":"x"}'
req 403 GET    /api/usuarios
echo "== Autorização por papel: ALUNO continua lendo conteúdo (200) =="
req 200 GET    /api/areas
req 200 GET    /api/questoes
echo "== Autorização por papel: ADMIN (200) e limite do admin (403) =="
como_admin req 200 GET /api/usuarios
como_admin req 200 GET /api/areas/$A
como_admin req 403 GET /api/usuarios/$U

echo "== Usuário =="
req 200 GET  /api/usuarios/$U
req 200 PUT  /api/usuarios/$U '{"nomeUsuario":"aluno'$S'","email":"aluno'$S'@teste.com","senha":"654321","dataNascimento":"2008-05-10","escola":"Escola Nova","serie":"3ª Série"}'
req 403 GET  /api/usuarios/999999
req 400 POST /api/usuarios '{"nomeUsuario":"","email":"invalido","senha":"","dataNascimento":"2999-01-01","escola":"","serie":""}'
req 400 POST /api/usuarios '{"nomeUsuario":"x'$S'","email":"x'$S'@t.com","senha":"1","dataNascimento":"2008-05-10","escola":"E","serie":"4ª Série"}'

echo "== Área / Disciplina / Tópico =="
req 200 GET  /api/areas
req 200 GET  /api/areas/$A
req 200 GET  /api/disciplinas
req 200 GET  /api/disciplinas/$D
req 200 GET  /api/topicos
req 200 GET  /api/topicos/$T
como_admin req 200 PUT /api/topicos/$T '{"nome":"Funções do 2º grau","disciplinaId":'$D'}'

echo "== Prova / Questão =="
req 200 GET  /api/provas
req 200 GET  /api/provas/$P
req 200 GET  /api/questoes
req 200 GET  /api/questoes/$Q1
como_admin req 200 PUT  /api/questoes/$Q1 '{"numero":1,"enunciado":"Enunciado editado","letraCorreta":"B","provaId":'$P',"topicoId":'$T',"alternativas":[{"letra":"A","texto":"opção A"},{"letra":"B","texto":"opção B"}]}'
como_admin req 400 POST /api/questoes '{"numero":9,"enunciado":"sem alternativas","letraCorreta":"A","provaId":'$P',"topicoId":'$T'}'

echo "== Alternativa =="
req 200 GET  "/api/alternativas?questaoId=$Q1"
como_admin req 201 POST /api/alternativas '{"id":'$Q1',"letra":"E","texto":"opção E"}'; AL=$(id)
req 200 GET  /api/alternativas/$AL
como_admin req 200 PUT  /api/alternativas/$AL '{"id":'$Q1',"letra":"E","texto":"opção E editada"}'
como_admin req 409 POST /api/alternativas '{"id":'$Q1',"letra":"A","texto":"duplicada"}'
como_admin req 400 POST /api/alternativas '{"id":'$Q1',"letra":"Z","texto":"letra inválida"}'

echo "== Simulado + questões do simulado =="
req 201 POST /api/simulados '{"usuarioId":'$U',"nome":"Simulado 1","tempoLimiteMinutos":60}'; SIM=$(id)
req 200 GET  /api/simulados/$SIM
req 200 GET  /api/simulados/usuario/$U
req 200 PUT  /api/simulados/$SIM '{"usuarioId":'$U',"nome":"Simulado 1 editado","tempoLimiteMinutos":90}'
req 201 POST /api/simulados/$SIM/questoes '{"questaoId":'$Q1',"ordem":1}'
req 201 POST /api/simulados/$SIM/questoes '{"questaoId":'$Q2',"ordem":2}'
req 409 POST /api/simulados/$SIM/questoes '{"questaoId":'$Q1',"ordem":3}'
req 409 POST /api/simulados/$SIM/questoes '{"questaoId":'$Q3',"ordem":1}'
req 200 GET  /api/simulados/$SIM/questoes
req 200 PUT  /api/simulados/$SIM/questoes/$Q2 '{"questaoId":'$Q2',"ordem":3}'

echo "== Tentativa / Resposta =="
req 201 POST /api/tentativas '{"usuarioId":'$U',"simuladoId":'$SIM'}';              TE=$(id)
req 200 GET  /api/tentativas/$TE
req 201 POST /api/respostas '{"usuarioId":'$U',"questaoId":'$Q1',"letraMarcada":"B","tentativaId":'$TE'}'; R=$(id)
req 200 GET  /api/respostas/$R
req 200 GET  /api/respostas/usuario/$U
req 200 GET  /api/respostas/tentativa/$TE
req 200 PATCH /api/tentativas/$TE/finalizar
req 409 PATCH /api/tentativas/$TE/finalizar
req 409 POST /api/respostas '{"usuarioId":'$U',"questaoId":'$Q2',"letraMarcada":"A","tentativaId":'$TE'}'
req 200 GET  /api/tentativas/usuario/$U

echo "== Meta / Atividade / Token / Prova salva =="
req 201 POST /api/metas '{"usuarioId":'$U',"areaId":'$A',"taxaDesejada":80,"dataAlvo":"2027-12-01"}'; M=$(id)
req 200 GET  /api/metas/$M
req 200 GET  /api/metas/usuario/$U
req 200 PUT  /api/metas/$M '{"usuarioId":'$U',"areaId":'$A',"taxaDesejada":90,"dataAlvo":"2027-12-01"}'
req 400 POST /api/metas '{"usuarioId":'$U',"areaId":'$A',"taxaDesejada":500}'
req 201 POST /api/atividades '{"usuarioId":'$U',"areaId":'$A',"tipo":"RESPOSTA"}';   AT=$(id)
req 200 GET  /api/atividades/$AT
req 200 GET  /api/atividades/usuario/$U
req 201 POST /api/tokens '{"usuarioId":'$U',"tipo":"VERIFICACAO_EMAIL"}'
COD=$(echo "$BODY" | grep -o '"codigo":"[^"]*"' | head -1 | cut -d'"' -f4)
req 200 GET  /api/tokens/usuario/$U
req 200 PATCH /api/tokens/validar/$COD
req 201 POST /api/provas-salvas/$U/$P
req 200 GET  /api/provas-salvas/usuario/$U

echo "== Autorização: usuário B não mexe nos dados do usuário A =="
req 201 POST /api/usuarios '{"nomeUsuario":"outro'$S'","email":"outro'$S'@teste.com","senha":"123456","dataNascimento":"2008-05-10","escola":"Escola B","serie":"3ª Série"}'; U2=$(id)
TOKEN_A="$TOKEN"
req 200 POST /api/auth/login '{"email":"outro'$S'@teste.com","senha":"123456"}'; TOKEN=$(tk)
req 200 GET    /api/usuarios/$U2
req 403 GET    /api/usuarios/$U
req 403 PUT    /api/usuarios/$U '{"nomeUsuario":"aluno'$S'","email":"aluno'$S'@teste.com","senha":"654321","dataNascimento":"2008-05-10","escola":"Invadida","serie":"3ª Série"}'
req 403 DELETE /api/usuarios/$U
req 403 GET    /api/simulados/$SIM
req 403 GET    /api/simulados/usuario/$U
req 403 PUT    /api/simulados/$SIM '{"usuarioId":'$U2',"nome":"invadido"}'
req 403 DELETE /api/simulados/$SIM
req 403 POST   /api/simulados '{"usuarioId":'$U',"nome":"em nome de outro"}'
req 403 GET    /api/tentativas/$TE
req 403 GET    /api/tentativas/usuario/$U
req 403 PATCH  /api/tentativas/$TE/finalizar
req 403 DELETE /api/tentativas/$TE
echo "-- questões do simulado --"
req 403 GET    /api/simulados/$SIM/questoes
req 403 POST   /api/simulados/$SIM/questoes '{"questaoId":'$Q3',"ordem":5}'
req 403 PUT    /api/simulados/$SIM/questoes/$Q2 '{"ordem":1}'
req 403 DELETE /api/simulados/$SIM/questoes/$Q2
echo "-- respostas --"
req 403 GET    /api/respostas/$R
req 403 GET    /api/respostas/usuario/$U
req 403 GET    /api/respostas/tentativa/$TE
req 403 POST   /api/respostas '{"usuarioId":'$U',"questaoId":'$Q3',"letraMarcada":"A"}'
req 403 DELETE /api/respostas/$R
echo "-- metas --"
req 403 GET    /api/metas/$M
req 403 GET    /api/metas/usuario/$U
req 403 POST   /api/metas '{"usuarioId":'$U',"areaId":'$A',"taxaDesejada":70}'
req 403 PUT    /api/metas/$M '{"usuarioId":'$U',"areaId":'$A',"taxaDesejada":10}'
req 403 DELETE /api/metas/$M
echo "-- atividades --"
req 403 GET    /api/atividades/$AT
req 403 GET    /api/atividades/usuario/$U
req 403 POST   /api/atividades '{"usuarioId":'$U',"areaId":'$A',"tipo":"RESPOSTA"}'
req 403 DELETE /api/atividades/$AT
echo "-- tokens e provas salvas --"
req 403 GET    /api/tokens/usuario/$U
req 403 POST   /api/tokens '{"usuarioId":'$U',"tipo":"VERIFICACAO_EMAIL"}'
req 403 GET    /api/provas-salvas/usuario/$U
req 403 POST   /api/provas-salvas/$U/$P
req 403 DELETE /api/provas-salvas/$U/$P
[ "$LIMPAR" = "1" ] && req 204 DELETE /api/usuarios/$U2
TOKEN="$TOKEN_A"

if [ "$LIMPAR" = "1" ]; then
  echo; echo "############ FASE 3: LIMPAR ############"
  req 204 DELETE /api/provas-salvas/$U/$P
  req 204 DELETE /api/respostas/$R
  req 204 DELETE /api/tentativas/$TE
  req 204 DELETE /api/simulados/$SIM/questoes/$Q1
  req 204 DELETE /api/simulados/$SIM/questoes/$Q2
  req 204 DELETE /api/simulados/$SIM
  req 204 DELETE /api/atividades/$AT
  req 204 DELETE /api/metas/$M
  como_admin req 204 DELETE /api/alternativas/$AL
  como_admin req 204 DELETE /api/questoes/$Q1
  como_admin req 204 DELETE /api/questoes/$Q2
  como_admin req 204 DELETE /api/questoes/$Q3
  como_admin req 204 DELETE /api/provas/$P
  como_admin req 204 DELETE /api/topicos/$T
  como_admin req 204 DELETE /api/disciplinas/$D
  como_admin req 204 DELETE /api/areas/$A
  req 204 DELETE /api/usuarios/$U
else
  echo; echo "(Dados mantidos no banco)"
fi

echo; echo "Resultado: $OK ok, $FAIL com divergência"