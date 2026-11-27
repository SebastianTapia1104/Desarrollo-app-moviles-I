# Pizzería

Aplicación Android para registrar clientes y pedidos de pizza. Al abrir, la pantalla aparece con un fundido y un indicador de carga. Un menú en la barra superior lleva a inicio, clientes, productos y pedidos.

El código está en la carpeta `PizzeriaApp`, junto a este archivo. El proyecto también puede ir empaquetado en un zip con el mismo nombre de carpeta. Las imágenes de `capturas/` muestran la pantalla corriendo en un emulador.

## Cómo verla

1. Abre la carpeta `PizzeriaApp` con Android Studio. Si solo tienes el archivo comprimido, descomprímelo y abre esa carpeta.
2. Espera a que Gradle termine de sincronizar. El proyecto tiene tres módulos: `app`, `datos` y `utilidades`.
3. En Device Manager usa un emulador con Android 7.0 (API 24) o superior. La captura de este repositorio se hizo en un Pixel 4.
4. Pulsa Run. La actividad que se abre es `MainActivity`.

La app pide como mínimo API 24 porque usa Jetpack Compose. En un teléfono o emulador más antiguo no instala.

## Qué aparece en pantalla

La barra superior tiene un botón de menú. Al pulsarlo se despliega un menú con Inicio, Clientes, Productos y Pedidos, cada uno con su ícono. Elegir otra sección oculta la pantalla actual con un fundido, muestra un indicador circular y un mensaje (“Cargando clientes...”, “Cargando productos...”, “Cargando pedidos...” o “Generando resumen...”) y luego presenta la sección nueva con otro fundido.

Al iniciar, ese mismo indicador dice primero “Cargando datos...” y después “Generando resumen...”. Cuando termina, aparece el saludo y la tarjeta:

- Clientes registrados: 1
- Pedidos realizados: 1
- Último cliente: Ana

Ese primer pedido lo arma `crearPedidoDemo()`: Ana, correo `ana@mail.co.uk`, teléfono `569876543210` mostrado como `+56 (987) 654-3210`, cuatro Pepperoni con fecha 8 de noviembre de 2026 y repartidor Carlos Muñoz, de Providencia.

La sección Pedidos tiene el formulario. Se elige nombre, correo, teléfono de 12 dígitos, zona, pizza y cantidad, y se pulsa **Registrar pedido**. Mientras se guarda, el indicador dice “Registrando pedido...” y luego “Generando resumen...”. Si los datos sirven y hay stock y repartidor, el pedido entra a la lista y la tarjeta cambia: sube el número de pedidos y, si el cliente es nuevo, también el de clientes. El último nombre pasa a ser el que se acaba de guardar. Un cliente con el mismo nombre y el mismo correo no se vuelve a crear.

Si el correo, el teléfono, la zona o la cantidad no sirven, o si falta un ingrediente, la pantalla muestra el motivo y el resumen no cambia.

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

En el formulario se puede elegir cualquiera de las tres pizzas. Cada una gasta una unidad de cada ingrediente de su receta por cada unidad pedida.

| Pizza | Precio | Promoción de noviembre | Receta |
| --- | ---: | --- | --- |
| Pepperoni | 8990 | Sí | masa, salsa, queso, pepperoni |
| Cuatro Quesos | 9990 | No | masa, salsa, queso |
| Hawaiana | 9490 | Sí | masa, salsa, queso, jamón, piña |

Dos productos se consideran el mismo cuando coinciden el nombre, sin mirar mayúsculas, y la categoría. Dos clientes se consideran el mismo cuando coinciden el nombre y el correo, también sin mirar mayúsculas.

Un correo válido se compara en minúsculas. La parte anterior a la `@` no puede empezar ni terminar con un punto, ni llevar dos puntos seguidos. El dominio puede tener subdominios, como `mail.co.uk`. Un teléfono válido tiene exactamente doce dígitos, código de país incluido.

## Dónde está cada cosa

El proyecto Gradle tiene tres módulos. `app` es la interfaz. `datos` guarda clientes, pizzas, pedidos, stock y el cálculo. `utilidades` guarda el dinero en centavos, las validaciones y los porcentajes. `app` depende de `datos`, y `datos` depende de `utilidades`.

```text
PizzeriaApp
├── app            Pantalla Compose, MainActivity y PizzeriaViewModel
├── datos          Cliente, producto, pedido, inventario y crearPedidoDemo()
└── utilidades     Correo, teléfono, zonas, centavos y porcentajes
```

`MainActivity` abre la pantalla, el menú y las transiciones. `PizzeriaViewModel` publica con LiveData si hay una carga en curso, el mensaje de esa carga y el resumen. Las altas y los cambios de sección corren en una corrutina.

El saludo está en `app/src/main/res/values/strings.xml`, en el recurso `bienvenida`. Cambiar ese texto cambia el título de la pantalla.
