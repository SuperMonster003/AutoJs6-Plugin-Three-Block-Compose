3-Block Compose permite que los scripts de AutoJs6 usen interfaces de Jetpack Compose y Material 3: el script declara la interfaz mediante `compose` y el plugin la muestra como página en modo UI, ventana flotante o cuadro de diálogo. El plugin incluye además un diseñador visual y una galería de componentes, que se abren desde su icono.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. Abra 3-Block Compose desde su icono y toque el botón + "Nuevo proyecto", o elija "Importar script o zip" en el menú.
3. Seleccione un nodo en el lienzo o en "Esquema", modifíquelo en la página "Propiedades" y toque "Guardar" al terminar.
4. En el menú de la página de edición, elija "Ejecutar en AutoJs6" para ejecutar el script, o "Abrir en el editor de AutoJs6" para seguir escribiéndolo.

### Funciones principales

- **Componentes Material 3**: texto, botones, campos de entrada, listas, navegación, menús, selectores de fecha, etc., con estado, eventos y cadenas de modificadores.
- **Varios contenedores**: `compose.mount` muestra una página en modo UI, `compose.floaty` crea una ventana flotante, `compose.dialog` muestra un cuadro de diálogo y `compose.attach` se integra en un diseño XML.
- **Diseñador visual**: edita proyectos JavaScript, TSX y "UI (XML)", con un lienzo y las páginas "Esquema", "Propiedades", "Estado" y "Consola", y muestra los resultados de "Validación" mientras edita.
- **Vista previa interactiva**: con "Interactuar" activado, un proyecto JavaScript se ejecuta en un entorno aislado y restringido dentro del plugin; un proyecto "UI (XML)" lo ejecuta de verdad AutoJs6 tras una confirmación la primera vez.
- **Galería de componentes**: "Galería de componentes" muestra la vista previa y el script de los componentes por categoría, con "Copiar script" y "Ejecutar en AutoJs6".
- **Integración con el editor**: "Abrir en el diseñador de 3-Block Compose" en el menú del editor de AutoJs6 edita directamente el script actual, y el editor carga los cambios al volver después de guardar.
- **Proyectos**: importe scripts, archivos zip y carpetas, use "Exportar a un archivo", o entregue un proyecto a AutoJs6 con "Importar a los scripts de AutoJs6".

### Uso en scripts

Un script en modo UI guarda el estado con `compose.state` y pasa una función de renderizado a `compose.mount`; la interfaz se actualiza cuando cambia el estado:

```js
'ui';

let count = compose.state(0);
compose.mount(function () {
    return compose.Column({padding: 16},
        compose.Text({key: 'count', text: 'Count: ' + count.value}),
        compose.Button({key: 'increment', onClick: function () {
            count.value++;
        }}, 'Increment'));
});
```

- Un script sin modo UI puede crear una ventana flotante con `compose.floaty` después de conceder a AutoJs6 el permiso de ventana flotante; sin él, la llamada informa `PERMISSION_REQUIRED` y no abre la página de permisos.
- Los archivos `.tsx` pueden describir la interfaz con etiquetas TSX, lo que requiere el plugin TypeScript Engine; los scripts `.js` normales no lo necesitan.
- En Bun, use `host.compose` tras activar `ui.compose` en la página de ajustes del plugin Bun Runtime.

### Requisitos

- Android 7.0 o posterior, AutoJs6 6.8.0 o posterior.
- Los proyectos TSX del diseñador requieren TypeScript Engine 0.7.0 o posterior; sin él se abren como código fuente de solo lectura.
- Ejecutar un proyecto JavaScript en la vista previa interactiva requiere Android 8.0 o posterior; la vista previa interactiva de un proyecto "UI (XML)" requiere Android 13 o posterior, y los campos de entrada del lienzo solo reciben el teclado a partir de Android 15.
- El diseñador puede editar proyectos sin AutoJs6; ejecutar, abrir en el editor de AutoJs6 y la vista previa del diseño requieren tener AutoJs6 instalado.

### Preguntas frecuentes

**Motivos por los que las llamadas a `compose` informan un error**

`compose` lo proporciona AutoJs6 y lo renderiza este plugin. Las llamadas fallan cuando este plugin no está instalado, está desactivado o no es compatible con AutoJs6; active o actualice este plugin en el Centro de plugins y vuelva a ejecutar el script, o compruébelo antes con `compose.isAvailable()`.

**Casos en que el montaje pide el modo UI**

`compose.mount` solo funciona en scripts en modo UI; añada `'ui';` al principio del script. Un script sin modo UI puede usar `compose.floaty` o `compose.dialog` en su lugar.

**Casos en que el diseñador ejecuta scripts**

Al editar, el diseñador solo analiza el script y lo previsualiza con el renderizador del plugin; los manejadores de eventos no se ejecutan. Con "Interactuar" activado, un proyecto JavaScript se ejecuta en un entorno aislado que solo ofrece compose, console, toast y temporizadores, y una ejecución de más de unos 3 segundos se detiene; un proyecto "UI (XML)" lo ejecuta completo AutoJs6, así que los efectos como el acceso a archivos o a la red ocurren de verdad.

**Motivos por los que el diseñador se niega a abrir algunos scripts**

El diseñador solo reconoce las declaraciones `compose.state` de nivel superior y una única llamada a `compose.mount`, `compose.floaty` o `compose.dialog`, y conserva las demás sentencias tal cual. Las estructuras que no corresponden al lienzo, como varios montajes o una raíz que no es un componente compose, se rechazan indicando la línea y la columna.

**Uso de este plugin en aplicaciones empaquetadas**

Una aplicación empaquetada también necesita, al ejecutarse, un 3-Block Compose compatible instalado y activado en el dispositivo, y su estado de activación se registra por separado para esa aplicación.

Consulte [Documentación de AutoJs6 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose) para la API completa, [Documentación de AutoJs6 > Diseñador de 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner) para el diseñador, y la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose) para más información.
