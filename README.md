# Pizzería Kotlin

Aplicación de consola para operar el día de una pizzería. Registra clientes y pedidos, comprueba que haya ingredientes antes de descontar el inventario, calcula el total con descuento, promoción e IVA, y asigna un repartidor de la misma zona que tenga menos pedidos pendientes.

El código del programa está en la carpeta `PizzasKotlin`.

## Requisitos

- IntelliJ IDEA
- JDK 21

## Cómo ejecutarlo

1. Abre la carpeta `PizzasKotlin` en IntelliJ IDEA.
2. Espera a que el IDE importe el módulo y reconozca el JDK 21. El proyecto usa la biblioteca estándar de Kotlin y `kotlin-reflect`.
3. Abre `PizzasKotlin/src/pizzeria/app/Main.kt`.
4. Ejecuta `main` con el botón verde situado a la izquierda de la función, o con clic derecho y **Run 'MainKt'**.

No hay pantallas. Todas las preguntas y respuestas aparecen en la consola inferior. Cada dato se escribe y se confirma con Enter. Si un dato no sirve, el programa explica el problema y vuelve a preguntar ese mismo campo. No sigue adelante con un valor inventado.

El menú ofrece seis opciones:

1. Registrar pedido
2. Cambiar estado de un pedido
3. Reabastecer ingrediente
4. Ver reporte del día
5. Combinar dos pedidos
6. Salir

Se pueden registrar hasta 20 pedidos en una misma ejecución. Al cerrar el programa, esos datos se pierden: no hay base de datos.

## Catálogo y stock inicial

Hay tres pizzas. Pepperoni y Hawaiana están marcadas como promocionables. Cuatro Quesos no.

| Pizza | Precio | Ingredientes |
|---|---:|---|
| Pepperoni | 8990 | masa, salsa, queso, pepperoni |
| Cuatro Quesos | 9990 | masa, salsa, queso |
| Hawaiana | 9490 | masa, salsa, queso, jamon, pina |

Cada pizza consume una unidad de cada ingrediente de su receta. Cuatro Pepperoni necesitan, por ejemplo, 4 de masa, 4 de salsa, 4 de queso y 4 de pepperoni.

El inventario parte con masa, salsa y queso en 20, pepperoni en 10, y jamón y piña en 4. Por eso un pedido de 5 Hawaiana se rechaza hasta que se repongan jamón y piña con la opción 3 del menú.

## Cómo se registra un pedido

El registro pide primero los productos y después al cliente. El inventario no se toca mientras algún dato siga siendo inválido, ni cuando no queda un repartidor disponible en la zona.

1. Se elige el número de la pizza. El `0` termina la selección. Tiene que haber al menos una línea.
2. La cantidad debe estar entre 1 y 100. `0`, `101` o un texto se rechazan y se vuelven a pedir.
3. Nombre del cliente. No puede quedar vacío.
4. Zona. Solo se aceptan Providencia, Nunoa o Santiago. Otra comuna, por ejemplo Maipu, se rechaza.
5. Teléfono. Se escriben 12 dígitos, con el código de país incluido. `569876543210` queda guardado como `+56 (987) 654-3210`. Si faltan o sobran dígitos, se vuelve a pedir.
6. Correo con la forma `nombre@dominio.com`. `maria@correo.cl` es válido. `correo-malo` no lo es.
7. Fecha del pedido en formato `aaaa-mm-dd`.
8. Notas. Si se deja la línea vacía, el resumen muestra "Sin notas".

Con el cliente ya validado, el programa busca un repartidor y después revisa el stock. Si faltan ingredientes, nombra cada uno con la cantidad disponible y la necesaria, indica cómo reponerlo y deja el inventario igual. Si hay stock, descuenta las unidades y guarda el pedido en estado **En preparación**.

Un cliente con el mismo nombre y el mismo correo no se vuelve a crear: se reutiliza la ficha existente. Un producto con el mismo nombre y la misma categoría tampoco se duplica en el registro de productos.

## Cómo se calcula el total

El total sale de las líneas que el pedido tiene en ese momento. Si esas líneas cambian, el total se calcula de nuevo.

1. Subtotal: precio de cada pizza por su cantidad.
2. Descuento del 10% sobre el subtotal cuando la cantidad total de pizzas es mayor que 3. Tres pizzas no alcanzan el descuento.
3. Descuento de promoción del 5%, solo sobre las pizzas promocionables, cuando la fecha del pedido está entre el 1 y el 30 de noviembre de 2026.
4. IVA del 19% sobre lo que queda después de restar ambos descuentos.

Cuatro Pepperoni pedidas el 8 de noviembre de 2026 quedan así: subtotal 35960, descuento por cantidad 3596, descuento de promoción 1798, impuestos 5807.54 y total 36373.54. Tres Cuatro Quesos pedidas fuera de noviembre no tienen ninguno de los dos descuentos.

## Estados y repartidores

Un pedido nuevo está en **En preparación**. Desde el menú puede pasar a **Listo** y, solo desde **Listo**, a **En camino**. Pedir **En camino** mientras sigue en preparación no cambia el estado.

Los repartidores son Carlos Muñoz y Diego Soto en Providencia, Ana Rojas en Nunoa y Luis Pérez en Santiago. La asignación mira tres cosas: que el repartidor esté disponible, que su zona sea la del cliente y que tenga menos de 3 pedidos que todavía no van en camino. Si hay más de uno, se elige el de menor carga. En Providencia, el primer pedido queda con Carlos Muñoz y el siguiente con Diego Soto. No se usa un repartidor de otra zona para completar un dato incorrecto.

La opción 4 lista los pedidos del día. Cuenta como pendiente el que está en preparación o listo, y como completado el que ya va en camino.

## Combinar pedidos

La opción 5 pide dos identificadores. El programa suma las líneas de ambos, conserva el cliente, la fecha y el repartidor del primero, y recalcula subtotal, descuentos e IVA con esa cantidad nueva. El resultado se guarda como un pedido distinto, otra vez en **En preparación**. Esta operación no vuelve a descontar ingredientes: el stock ya se descontó cuando se creó cada pedido original.

## Qué muestra el resumen

Al guardar un pedido, o al combinar dos, la consola imprime un resumen en cinco bloques separados:

- Cliente: nombre, teléfono, correo, zona, fecha y notas.
- Productos: nombre, precio, cantidad, si es promocionable y el detalle de la receta.
- Totales: subtotal, cada descuento, impuestos y total final.
- Estado: identificador, estado, repartidor, su carga y el stock que quedó.
- Revisión de las clases: el cliente separado en nombre, correo y teléfono; los productos promocionables; si dos pizzas del mismo nombre se consideran la misma; y la lista de propiedades y métodos de pedido, producto y cliente.

## Estructura del código

```text
PizzasKotlin/src/pizzeria
├── app            Menú, registro y las secciones del resumen
├── modelo         Cliente, repartidor, pizzas, pedido y estados
├── inventario     Cantidades de ingredientes y reposición
├── servicio       Cálculo de totales, descuento de stock y revisión de clases
└── util           Constantes, validación de datos y formato de dinero
```
