# PicPay Simplificado

API REST para o desafio backend PicPay Simplificado.

## Regras implementadas

- Usuários podem ser comuns (`COMMON`) ou lojistas (`MERCHANT`).
- CPF/CNPJ (`document`) e e-mail são únicos.
- Usuários comuns podem enviar dinheiro.
- Lojistas apenas recebem dinheiro.
- A transferência valida saldo antes de movimentar valores.
- A transferência consulta o autorizador externo antes de confirmar a operação.
- A operação é transacional: em caso de erro, os saldos não são persistidos parcialmente.
- Após a transferência, a API chama o serviço externo de notificação.

## Endpoints

### Criar usuário

```http
POST /users
Content-Type: application/json
```

```json
{
  "firstName": "Ana",
  "lastName": "Silva",
  "document": "11111111111",
  "email": "ana@example.com",
  "password": "123456",
  "balance": 100.00,
  "userType": "COMMON"
}
```

### Listar usuários

```http
GET /users
```

### Transferir

```http
POST /transfer
Content-Type: application/json
```

```json
{
  "value": 25.00,
  "payer": 1,
  "payee": 2
}
```

## Configuração

Por padrão a aplicação usa H2 em memória e os endpoints oficiais do desafio:

```properties
picpay.authorization.url=https://util.devi.tools/api/v2/authorize
picpay.notification.url=https://util.devi.tools/api/v1/notify
```

Essas URLs podem ser sobrescritas por propriedade ou argumento de linha de comando.

## Como rodar

```bash
./mvnw spring-boot:run
```

## Testes

```bash
./mvnw test
```
