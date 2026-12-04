# Diagrama de Estado — Cobrança

Este diagrama representa os estados e transições de uma cobrança conforme implementados no sistema.

```mermaid
stateDiagram-v2
    [*] --> PENDENTE: criar cobrança / contratar plano

    PENDENTE --> PENDENTE: notificar vencimento próximo
    PENDENTE --> ATRASADO: atualizarAtrasadas() [vencimento < hoje - 2 dias] / notificar atraso
    PENDENTE --> PAGO: pagar() [data de pagamento <= hoje]
    ATRASADO --> PAGO: pagar() [data de pagamento <= hoje]

    PAGO --> [*]
    note right of PAGO: Pagamento duplicado lança erro
```

## Regras observadas

- A cobrança é criada com status `PENDENTE`.
- A rotina automática notifica cobranças pendentes com vencimento entre hoje e os próximos dois dias; a cobrança permanece `PENDENTE`.
- A cobrança passa a `ATRASADO` quando `dataVencimento < hoje - 2 dias`; nessa transição, o sistema notifica atraso.
- O pagamento pode ser registrado a partir de `PENDENTE` ou `ATRASADO`, desde que a data não seja futura e a forma de pagamento esteja informada.
- Uma cobrança `PAGO` não pode ser paga novamente.
- A carência de dois dias é representada como condição para a transição a `ATRASADO`; não é um evento ou estado separado.
- A atualização administrativa permite definir o status diretamente.
