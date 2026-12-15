Petalyn
E-commerce floral e painel administrativo para gestão de arranjos e categorias.

Stack: Java 21, Spring Boot, JPA/Hibernate, MySQL (petalyn_db), HTML, CSS e Vanilla JS.

Estrutura: API REST (/api/categorias, /api/produtos, /api/produtos/{slug}), DTOs (ProdutoRequestDTO, ProdutoResponseDTO), serviço e repositórios, além de admin.html, admin.css e scripts/admin.js.

Como rodar
Crie o banco petalyn_db no MySQL e garanta que o serviço esteja ativo.

Suba a API em http://localhost:8080:

PowerShell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.password=SUA_SENHA_DO_MYSQL"
Abra a interface (ex.: [http://127.0.0.1:5500/admin.html](http://127.0.0.1:5500/admin.html)) com CORS liberado para POST/GET/OPTIONS.
