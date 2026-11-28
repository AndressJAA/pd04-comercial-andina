# Evidencias de ejecuci?n

Generadas por scripts/evidencias.py contra un proceso Java real, puerto 18085,
con H2 en memoria aislada, sin borrar datos existentes.
http.json registra solicitudes, c?digos y respuestas. respuestaJSON conserva
el JSON original y su precisi?n decimal; respuesta es una representaci?n
auxiliar para lectura. Los c?lculos de comprobaci?n utilizan Decimal.

clean-verify.log y junit-*.txt corresponden a la compilaci?n final.
Las restricciones SQL de fallo_prueba que aparecen en logs de JUnit son
fallos deliberados para comprobar rollback. Las credenciales presentes
en c?digo de pruebas son exclusivamente ficticias y no son valores por
defecto de producci?n.

No se ejecut? PostgreSQL, Docker ni Render. No se ha generado informe PDF.
