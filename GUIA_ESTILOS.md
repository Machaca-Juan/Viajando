# Guía visual de Viajando

Los estilos compartidos viven en `app/src/main/java/com/example/viajando/ui/theme` y `ui/components`. Los tres módulos deben consumirlos para mantener una apariencia coherente.

## Colores

- Fondo claro de pantalla: `#F4F5F7`; encabezados y campos de escritura blancos.
- Fondo de tarjeta común: blanco en modo claro y azul marino en modo oscuro.
- Fondo de botones principales: rosa pastel `#FFE5ED`.
- Fondo oscuro: `#0F172A`.
- Rosa de identidad y borde: `#FF5D8F`.
- Turquesa de identidad y borde: `#35C9B3`. Fondo turquesa claro: `#CCF4ED`.
- Texto claro: azul pizarra `#1E293B`; en tema oscuro, blanco `#FFFFFF`.

El turquesa identifica las acciones de viaje, la selección de Explorar y Viaje en la barra inferior y las tarjetas destacadas. El rosa pastel destaca las acciones principales. Las fichas de servicio tienen un relleno pálido relacionado con el borde. Usen `ViajandoOutlinedFieldColors()` para los campos de escritura y `MaterialTheme.colorScheme` para que el resto de los controles se adapte al modo activo.

## Tema claro, oscuro y botón de cambio

El modo de apariencia se guarda en el dispositivo con `PreferenciaApariencia`. Las pantallas con `ViajandoPageTitle` muestran el botón de sol/luna arriba a la derecha. El cambio se aplica a toda la app. Al instalarla, se usa el tema del dispositivo hasta que el usuario elija claro u oscuro.

## Componentes compartidos

Están en `ui/components`:

- `ViajandoButton` usa rosa pastel por defecto. El acento `TURQUESA` cambia el relleno y el borde.
- `ViajandoCard` usa esquinas de 12 dp. Para un bloque de viaje o una acción destacada, usen `ViajandoCardTipo.DESTACADA`.
- `ViajandoIcono` da un fondo turquesa a iconos acompañados por texto.
- `ViajandoPageTitle` ocupa todo el ancho, con una línea inferior y espacio para acciones como el botón de apariencia.
- `ViajandoGradientPanel`: panel compacto para una bienvenida o presentación breve.
- `ViajandoField`: campo común para formularios y búsqueda.
- `ViajandoStatusChip`: etiqueta para estados como pendiente, publicado o rechazado.

### Tarjetas de servicios

Pasen el tipo según la categoría con `tipoTarjetaServicio(categoria)`:

```kotlin
ViajandoCard(
    modifier = Modifier.fillMaxWidth(),
    tipo = tipoTarjetaServicio(lugar.categoria),
) {
    Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
    Text(lugar.zona, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
```

Las variantes reconocidas usan bordes turquesa para naturaleza, rosa para cultura, cálido para gastronomía y azul para alojamiento. Cada una tiene un relleno más tenue que su borde, con tonos propios para el modo oscuro.

### Formularios

```kotlin
ViajandoField(
    value = consulta,
    onValueChange = { consulta = it },
    label = "Buscar lugares",
    modifier = Modifier.fillMaxWidth(),
)
```

## Tipografía y espaciado

Usen `MaterialTheme.typography` para títulos, textos y etiquetas. La escala está basada en sans serif del sistema, con títulos moderados y pesos medios para mantener legibilidad sin ocupar demasiado espacio. Los estilos están en `Type.kt`. Para separación, usen `ViajandoEspacios` (`minimo`, `pequeno`, `contenido`, `pantalla`, `seccion`, `grande`, `extraGrande`) desde `Dimens.kt`.

## Reglas por módulo

- **Explorar:** catálogo, búsqueda, filtros y guardado de lugares. Usen tarjetas por categoría.
- **Viaje:** agrupar paradas por día, mostrar presupuesto y agregar mapa. Las paradas pueden usar tarjetas del mismo sistema visual.
- **Cuentas:** reutilizar tarjetas, campos y botones; el cambio de apariencia queda junto al título del perfil.
- **Mis negocios y administración:** para una ficha de servicio, usen la variante correspondiente a su categoría.

## Pantalla de inicio

`ViajandoSplashScreen` muestra la identidad visual mientras se prepara la navegación. El color de fondo inicial también sigue la paleta: blanco de día y `#0F172A` de noche.

La portada de Explorar incluye una fotografía local del Lago Titicaca. Autor: Ministerio de la Producción. La imagen se muestra con recorte y degradado dentro de la app. [Ficha de la foto y derechos](https://commons.wikimedia.org/wiki/File:Lago_Titicaca_en_la_region_Puno.jpg).
