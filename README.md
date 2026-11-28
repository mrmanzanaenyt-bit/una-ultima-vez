# Enhanced Backpack (Fabric, Minecraft 26.3)

## Compilar con GitHub (sin instalar nada)
1. Crea un repositorio NUEVO y vacio en GitHub.
2. Sube TODO el contenido de esta carpeta (src, build.gradle, gradle.properties, settings.gradle, .github).
3. Pestana Actions -> abre la ejecucion mas reciente. Cuando salga en verde, baja el artefacto "enhanced-backpack".
4. Usa el jar que NO termina en "-sources". Ponlo en la carpeta mods junto con Fabric API 0.166.2+26.3 o mas nuevo.

## Uso
- Receta mochila: saco (bundle) al centro, pepita de hierro arriba, cuero en el resto.
- Plugin de crafteo: mesa de crafteo rodeada de cuero. Plugin de horno: horno rodeado de cuero.
- Abrir: tecla B (configurable en Controles) o click derecho con la mochila en la mano.
- Equipar en la espalda: shift + click derecho (usa la ranura de pecho).
- /give @s enhancedbackpack:backpack  (tambien: horn_plugin, crafting_plugin)

## Ajustes
- Posicion en la espalda: constantes al inicio de src/client/java/com/enhancedbackpack/client/BackpackLayer.java
- Mensajes de diagnostico en el chat: EnhancedBackpack.DEBUG (poner en false al terminar de probar)
