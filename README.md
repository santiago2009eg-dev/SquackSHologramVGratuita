# SquackSHologramVGratuita 1.0 (Paper 1.20.1 en adelante)

by **SquackS** — Versión **gratuita** de SquackSHolograms: hologramas de texto gigantes (TextDisplay),
visibles desde muy lejos, con **5 movimientos** y **5 efectos** de partículas.

> La versión gratuita NO incluye items del juego ni cabezas como hologramas.

## Obtener el .jar
Compila con `build.bat` / `mvn clean package` (Java 17+ y Maven). El archivo queda en
`target/SquackSHologramVGratuita.jar`. También puedes subirlo a GitHub y descargarlo desde "Releases".

## Uso rápido
    /sqh create bienvenida &6&lSquackS
    /sqh scale bienvenida 40
    /sqh effect preset bienvenida fuego
    /sqh move add bienvenida flotar

Comando: `/sqh` (alias `/holo`, `/sholo`, `/squackholograms`). Permiso: `squackholograms.admin`.

## Los 5 movimientos
| movimiento | qué hace |
|---|---|
| `flotar` | sube y baja suave |
| `balanceo` | va de lado a lado |
| `orbitar` | gira en un círculo horizontal |
| `girar` | gira sobre sí mismo |
| `pulso` | se agranda y se encoge |

    /sqh move add <nombre> <tipo> [velocidad] [amplitud]
    /sqh move types | remove <nombre> <n> | clear <nombre> | list <nombre>

## Los 5 efectos
`fuego`, `corazon`, `nieve`, `magia`, `estrella`

    /sqh effect preset <nombre> <efecto>
    /sqh effect remove <nombre> <n> | clear <nombre> | list <nombre>

## Otros comandos
`create`, `delete`, `list`, `info`, `tp`, `movehere`, `addline`, `setline`, `removeline`, `scale`,
`billboard`, `bg`, `shadow`, `seethrough`, `align`, `viewrange`, `linewidth`, `rotate`, `reload`.

## Para verlos desde MUY lejos
1. `/sqh viewrange <nombre> <x>` -> x64 bloques (por defecto 16 = 1024).
2. `spigot.yml` -> `entity-tracking-range: display:` (súbelo, ej. 512).
3. `server.properties` -> `view-distance`.
4. Cliente: "Distancia de entidades" al máximo y partículas en "Todas".

## Compatibilidad
- Servidor: **Paper** 1.20.1 o superior. Java 17 o superior.
- En 1.20 y 1.20.1 los movimientos funcionan pero sin el suavizado de teletransporte (solo existe desde 1.20.2).
