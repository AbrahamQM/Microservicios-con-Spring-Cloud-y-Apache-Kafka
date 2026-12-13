\# Índice — Microservicios con Spring Cloud y Apache Kafka



\## 1. Comandos para Kafka inicial

\- \[Apuntes de la sección](./1-Comandos para kafka inicial.md)



\## 2. Prueba a enviar un mensaje desde consola

\- \[Apuntes de la sección](./2-Prueba a enviar un mensaje desde consola.md)



\## 3. Persistencia con MySQL

\- \[3.1. Instalación de MySQL en Docker y pruebas de conexión](./3.1-Instalación MySQL en docker.md)

\- \[3.2. Configuración de MySQL en products-command](./3.2-Configuración mysql en proyecto products-command.md)

\- \[3.3. Creación de la entidad Product](./3.3-Creación de la clase Entity Product de hibernate.md)

\- \[3.4. Creación del repositorio CRUD](./3.4-Creación del repositorio CRUD.md)

\- \[3.5. Implementación del servicio de negocio](./3.5-Implementación del componente Service de negocio.md)

\- \[3.6. Integración del servicio en ProductCommandConsumer](./3.6-Integración del service en ProductCommandConsumer.md)

\- \[3.7. Prueba End-to-End con persistencia](./3.7-Prueba End-to-End con persistencia en bbdd.md)



\## 4. Respuesta del microservicio y comunicación Request/Reply

\- \[4.0\_4.1. Patrón Request-Reply en Microservicio Products Command](./4.0\_4.1-Patrón Request-Reply en Microservicio Products Command.md)

\- \[4.2. Prueba del topic products.replies endesde el terminal y postman](./4.2-Prueba del topic products.replies endesde el terminal y postman.md)

\- \[4.3\_4.4. Añadimos (correlation ID)](./4.3\_4.4-Añadimos (correlation ID).md)

\- \[4.5\_4.6. Implementación en api del almacén de Replies pendientes y handler](./4.5\_4.6-Implementación en api del almacén de Replies pendientes y handler.md)

\- \[4.7. Preparación del service en api para soportar Request-Reply](./4.7-Preparación del service en api para soportar Request-Reply.md)





\## 5. CRUD completo con Request-Reply

\- \[5.0\_5.1. Implementación del READ  por ID](./5.0\_5.1-Implementación del READ  por ID.md)

\- \[5.2\_\_5.3\_\_5.4. Implementación del READ\_ALL UPDATE y DELETE](./5.2\_\_5.3\_\_5.4. Implementación del READ\_ALL UPDATE y DELETE.md)





\## 6. Consumo de respuestas en el cliente

\- \[6.1. Configuración del consumidor de respuestas](./6.1-Consumidor de respuestas.md)

\- \[6.2. Asociación de la respuesta con la solicitud](./6.2-Asociación de respuesta y solicitud.md)



\## 7. Prueba del flujo Request/Reply

\- \[7.1. Prueba End-to-End de solicitud y respuesta](./7.1-Prueba End-to-End Request-Reply.md)



\## 8. Grupos de consumidores y procesamiento paralelo

\- \[8.1. Group ID y offsets](./8.1-Group ID y offsets.md)

\- \[8.2. Particiones y distribución entre instancias](./8.2-Particiones y procesamiento paralelo.md)



\## 9. Ejecución e integración de los microservicios

\- \[9.1. Ejecución del entorno y los servicios](./9.1-Ejecución del entorno.md)

\- \[9.2. Verificación de topics y mensajes](./9.2-Verificación de topics y mensajes.md)



\## 10. Cierre y repaso del flujo completo

\- \[10.1. Recorrido del flujo de mensajería y persistencia](./10.1-Repaso del flujo completo.md)

