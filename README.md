# Chess Concept – Prueba de Concepto

Este proyecto es una **prueba de concepto** para un modelo modular que:
- **Lee** partidas en **PGN**, extrae jugadas en **SAN**.
- **Parte** de una posición **FEN**.
- **Resuelve** cada SAN a coordenadas internas (`rank`, `file`) sobre matriz 8×8.
- **Aplica** reglas (promoción, en-passant, enroque) y **valida legalidad**.

> Paquete raíz: `com.davidp.chessjourney`  
> Módulos clave: `model/`, `core/`, `io/`, `san/`, `gen/`, `rules/`

---

## Arquitectura (resumen)

- `io/Fen`: parsea FEN → `Board`.
- `san/SanParser`: SAN → `SanToken` (pieza, destino, desambiguación, promo, enroque).
- `gen/MoveGenerator`: genera movimientos **pseudolegales** compatibles con el token SAN.
- `rules/Legality`: filtra por **legalidad** (rey no en jaque, camino de enroque seguro).
- `san/SanResolver`: orquesta todo: SAN → candidatos → legales → aplica a `Board`.

---

## Diagrama de flujo

> Requiere soporte de Mermaid en tu visor (GitHub, GitLab, extensiones Markdown, etc.).

```mermaid
flowchart TD
    A[PGN] --> B[Limpieza (opcional)\nquitar comentarios/NAGs]
    B --> C[Lista de jugadas SAN]
    C -->|iteración| D[io.Fen.parse(FEN) → Board]
    D --> E[san.SanParser.parse(SAN) → SanToken]
    E --> F[gen.MoveGenerator.generateToSquare()\n/ generateCastles()]
    F --> G[rules.Legality.isLegal()\n• Rey propio no en jaque\n• Enroque no cruza casillas atacadas]
    G -->|descarta ilegales| F
    G --> H[san.SanResolver.sanToMove()\nselecciona único candidato]
    H --> I[gen.MoveGenerator.apply()\n• mueve pieza\n• promoción\n• en-passant\n• enroques\n• derechos de enroque\n• reloj 50\n• turno]
    I --> C
```

---

## Detalle de `Legality` (enroque)

El bloque:

```java
if (m.castleShort || m.castleLong) {
    AttackMap atkBefore = new AttackMap(before);
    int r = (us == Color.WHITE) ? 0 : 7;
    int[] files = m.castleShort ? new int[]{4,5,6} : new int[]{4,3,2};
    for (int f : files) {
        if (atkBefore.isSquareAttacked(r, f, us.opposite())) return false;
    }
}
```

Verifica que:
- El rey **no está en jaque** antes del enroque.
- **No atraviesa** casillas atacadas.
- **No termina** en casilla atacada.

---

## Quickstart (Maven)

```bash
mvn -q -DskipTests package
mvn test
```

Ejecutar demo (desde IntelliJ o con tu `main`):
```java
Board b = Fen.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
SanResolver r = new SanResolver(b);
r.sanToMove("e4"); r.sanToMove("c5"); r.sanToMove("Nf3");
```

---

## Alcance y pendientes

- ✅ POC funcional: FEN → SAN → coordenadas 8×8 → aplicación + legalidad.
- 🔜 Limpieza de PGN completa (comentarios `{}`, NAGs `$`, variantes `(...)`).
- 🔜 Tests adicionales (en-passant real en partida, desambiguaciones `Nbd2`, `R1e1`).
- 🔜 Exportar a PGN/JSON, integración con GUI.

---

## Licencia

Uso experimental/educativo. Sin garantías.
