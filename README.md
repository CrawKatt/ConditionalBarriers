# ConditionalBarriers

Mod Fabric para convertir los bloques `barrier` en puertas lógicas. Una barrera mantiene su colisión salvo que una condición, una regla de configuración o un override permita el paso.

## Estructura

- `api`: superficie pública para otros mods.
- `core`: evaluación de condiciones y estado sincronizado.
- `config`: lectura y validación de `config/conditionalbarriers.json`.
- `command`: comandos administrativos.
- `mixin`: único punto de integración con Minecraft.

El mod debe estar instalado en cliente y servidor: la decisión de colisión se evalúa en ambos lados para que el movimiento sea consistente.

## Configuración

El archivo se crea automáticamente en `config/conditionalbarriers.json`:

```json
{
  "defaultPassable": false,
  "rules": [
    { "type": "SPECTATOR", "action": "ALLOW" },
    { "type": "CREATIVE", "action": "ALLOW" },
    { "type": "SCOREBOARD_TAG", "action": "ALLOW", "value": "can_pass_barriers" },
    { "type": "OPERATOR_LEVEL", "action": "ALLOW", "operatorLevel": 4 }
  ]
}
```

Las reglas se revisan en orden; la primera que coincide decide. Si ninguna coincide, se usa `defaultPassable`. Los tipos disponibles son `CREATIVE`, `SPECTATOR`, `OPERATOR_LEVEL`, `PLAYER_NAME`, `PLAYER_UUID` y `SCOREBOARD_TAG`. Cada regla acepta `ALLOW` o `DENY`.

## Comandos

Requieren nivel de permiso 2:

```text
/conditionalbarriers on|off|status|reload
/cb on|off|status|reload
```

`off` deja las barreras sólidas; `on` activa la evaluación de reglas.

## API

Una condición debe devolver `ABSTAIN` para dejar que continúe la siguiente condición o la configuración:

```java
ConditionalBarriersApi.registerCondition(
        Identifier.of("mymod", "special_access"),
        context -> someCustomLogic(context.player())
                ? BarrierDecision.ALLOW
                : BarrierDecision.ABSTAIN
);
```

También se puede forzar el resultado para un jugador:

```java
ConditionalBarriersApi.setOverride(player, PlayerBarrierOverride.ALLOW);
ConditionalBarriersApi.setOverride(player, PlayerBarrierOverride.DEFAULT);
```

Los callbacks se ejecutan en cliente y servidor, por lo que deben usar datos disponibles en ambos lados.

## Desarrollo

Requiere Java 21, Minecraft 1.21.1, Fabric Loader y Fabric API.

```bash
./gradlew build
```
