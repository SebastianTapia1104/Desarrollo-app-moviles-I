# Pizzería

Aplicación Android que abre con un saludo y muestra un pedido ya calculado. No hay menú ni formularios: al iniciar, la pantalla arma un cliente, una pizza y un total, y los escribe en texto.

El código está en la carpeta `PizzeriaApp`, junto a este archivo. El mismo proyecto también va empaquetado en `Exp2_S4_Sebastian_Tapia.zip`. Las imágenes de `capturas/` son esa misma pantalla corriendo en un emulador.

## Cómo verla

1. Abre la carpeta `PizzeriaApp` con Android Studio. Si solo tienes el archivo comprimido, descomprímelo y abre esa carpeta.
2. Espera a que Gradle termine de sincronizar.
3. En Device Manager usa un emulador con Android 7.0 (API 24) o superior. La captura de este repositorio se hizo en un Pixel 4.
4. Pulsa Run. La actividad que se abre es `MainActivity`.

La app pide como mínimo API 24 porque usa Jetpack Compose. En un teléfono o emulador más antiguo no instala.

## Qué aparece en pantalla

Arriba, en grande:

> Bienvenidos a la mejor pizzería de la ciudad

Debajo, el pedido de ejemplo. El texto sale de `resumenLogicaImportada()` y queda así:

```text
Cliente: Ana
Correo: ana@mail.co.uk
Teléfono: +56 (987) 654-3210
Producto: Pepperoni - Precio: 8990.00 - Categoría: pizza - Ingredientes: masa, salsa, queso, pepperoni
Promoción: 2026-11-01 a 2026-11-30
Total de 4 Pepperoni: 36373.54
```

Ese pedido no se escribe a mano en la interfaz. El código crea los objetos y les pide el total.

- El cliente es Ana, de Providencia, con correo `ana@mail.co.uk`.
- El teléfono entra como los doce dígitos `569876543210` y se muestra como `+56 (987) 654-3210`: código de país, área entre paréntesis, y el resto partido en dos grupos.
- La pizza es Pepperoni, cuatro unidades, con fecha 8 de noviembre de 2026.
- El repartidor asociado es Carlos Muñoz, también de Providencia. La pantalla no imprime su nombre; sí lo guarda el pedido.
- El nombre, el correo y el teléfono que se ven salen de separar el cliente en tres partes: `(nombre, correo, telefono)`.

## Cómo sale el total 36373.54

Los precios se guardan en centavos enteros, no en decimales sueltos. Cada porcentaje se redondea al centavo más cercano (criterio HALF_UP) y el texto final siempre muestra dos decimales.

Pepperoni cuesta 8990 pesos. Cuatro unidades dan un subtotal de 35960.00.

Sobre ese subtotal se aplican dos descuentos, en este orden:

1. Descuento por cantidad. Si el pedido lleva más de 3 pizzas, se rebaja el 10% del subtotal. Tres pizzas no alcanzan. Cuatro sí: 3596.00.
2. Descuento de promoción. Pepperoni y Hawaiana están marcadas como promocionables. Cuatro Quesos no. Si la fecha del pedido cae entre el 1 y el 30 de noviembre de 2026, inclusive, se rebaja otro 5% solo sobre esas pizzas. El 8 de noviembre entra en el período, así que las cuatro Pepperoni aportan 1798.00. Una Cuatro Quesos pedida el mismo día no recibiría este 5%.

Lo que queda después de ambos descuentos es 30566.00. El IVA es el 19% de esa base: 5807.54. Sumado, el total es 36373.54.

La misma cuenta, en pesos:

| Concepto | Monto |
| --- | ---: |
| 4 × Pepperoni | 35960.00 |
| Descuento del 10% por cantidad | 3596.00 |
| Descuento del 5% de promoción | 1798.00 |
| Base imponible | 30566.00 |
| IVA 19% | 5807.54 |
| Total | 36373.54 |

Si la fecha estuviera fuera de noviembre, el 5% no se aplicaría. Si fueran tres pizzas o menos, tampoco se aplicaría el 10%.

## Qué pizzas conoce el modelo

La pantalla solo usa Pepperoni. En el código también están las otras dos, con su precio y su receta. Cada pizza gasta una unidad de cada ingrediente de esa receta por cada unidad pedida.

| Pizza | Precio | Promoción de noviembre | Receta |
| --- | ---: | --- | --- |
| Pepperoni | 8990 | Sí | masa, salsa, queso, pepperoni |
| Cuatro Quesos | 9990 | No | masa, salsa, queso |
| Hawaiana | 9490 | Sí | masa, salsa, queso, jamón, piña |

Dos productos se consideran el mismo cuando coinciden el nombre, sin mirar mayúsculas, y la categoría. Dos clientes se consideran el mismo cuando coinciden el nombre y el correo, también sin mirar mayúsculas.

Un correo válido se compara en minúsculas. La parte anterior a la `@` no puede empezar ni terminar con un punto, ni llevar dos puntos seguidos. El dominio puede tener subdominios, como `mail.co.uk`. Un teléfono válido tiene exactamente doce dígitos, código de país incluido.

## Dónde está cada cosa

Dentro de `PizzeriaApp`, el código de la aplicación vive en `app/src/main/java/com/duoc/pizzeriaapp`.

```text
com/duoc/pizzeriaapp
├── MainActivity.kt      Pantalla: el saludo y el texto del pedido
├── LogicaPizzeria.kt    Arma el cliente, la Pepperoni y el total que se muestran
├── modelo               Pizzas, cliente, repartidor, pedido y estados
├── inventario           Stock de ingredientes
├── servicio             Cálculo de totales, descuento de stock y revisión de clases
├── util                 Centavos, porcentajes, correo y teléfono
└── ui/theme             Colores y tipografía de la interfaz
```

El saludo está en `app/src/main/res/values/strings.xml`, en el recurso `bienvenida`. Cambiar ese texto cambia el título de la pantalla.
