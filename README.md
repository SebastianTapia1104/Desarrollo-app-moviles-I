# Pizzería Kotlin

Aplicación de consola para una pizzería. Registra clientes y pedidos, descuenta los ingredientes del inventario, calcula el total con descuento e IVA, y asigna un repartidor según la zona de entrega.

El código está en la carpeta `PizzasKotlin`.

## Requisitos

- IntelliJ IDEA
- JDK 21

## Cómo ejecutarlo

1. Abre la carpeta `PizzasKotlin` en IntelliJ IDEA.
2. Espera a que el IDE importe el módulo y reconozca el JDK 21.
3. Abre `PizzasKotlin/src/pizzeria/app/Main.kt`.
4. Ejecuta `main` con el botón verde o con **Run 'MainKt'**.

La interacción ocurre en la consola. El menú tiene cinco opciones:

1. Registrar pedido
2. Cambiar estado de un pedido
3. Reabastecer ingrediente
4. Ver reporte del día
5. Salir

Para registrar un pedido se elige una pizza del catálogo (Pepperoni, Cuatro Quesos o Hawaiana), la cantidad, y después los datos del cliente: nombre, zona, teléfono, correo y notas. Si el teléfono o el correo no tienen un formato válido, quedan como `(000) 000-0000` y `correo@invalido.com`. Si no se escriben notas, el resumen muestra "Sin notas".

## Qué hace con un pedido

Cada pizza consume una unidad de cada ingrediente de su receta. Si no hay stock suficiente, el pedido no se guarda y la consola indica qué ingredientes faltan. El stock inicial es bajo en jamón y piña, así que un pedido grande de Hawaiana puede rechazarse hasta reponer esos ingredientes con la opción 3 del menú.

El total se arma así:

- Subtotal: precio por cantidad.
- Descuento del 10% cuando el pedido supera las 3 pizzas.
- IVA del 19% sobre el monto ya descontado.

El pedido parte en **En preparación**. Desde el menú puede pasar a **Listo** y, solo desde ese estado, a **En camino**. El repartidor se elige por la zona del cliente (Providencia, Nunoa o Santiago). Si la zona no coincide con ninguno, se asigna el primero de la lista.

La opción 4 recorre los pedidos del día y los separa en pendientes y completados. Un pedido completado es el que ya está en camino.

## Estructura

```text
PizzasKotlin/src/pizzeria
├── app            Menú y flujo de la consola
├── modelo         Cliente, repartidor, producto y pedido
├── inventario     Stock de ingredientes
├── servicio       Cálculo de totales y descuento de stock
└── util           Constantes, validación de datos y formato
```
