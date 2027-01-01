# HibernateExample

Учебный проект курса Code Kitchen, вторая часть изучения Spring: работа с базой данных через Hibernate.
Первая часть (Spring Core и Spring MVC): [todo-list-web-application](https://github.com/ObsessedByWhatIDo/todo-list-web-application).

## Стек

- Java, Maven
- Hibernate ORM 7
- PostgreSQL 18 в Docker

## Как запустить

1. Поднять базу в Docker:

   ```
   docker run --name postgres-db2 -p 127.0.0.1:5432:5432 -v postgres-db2:/var/lib/postgresql -e POSTGRES_USER=mortician -e POSTGRES_PASSWORD=4321 -e POSTGRES_DB=hibernate_db -d postgres:18
   ```

2. Запустить `HibernateExample`: в консоли появятся SQL-запросы Hibernate.

Настройки подключения лежат в `src/main/resources/application.properties`. Пароль учебный, используется только локально.

## Заметки по урокам

### Урок 12. Docker + PostgreSQL

- Образ — шаблон, контейнер — его запущенный экземпляр. Контейнер использует ядро хост-ОС, поэтому легче ВМ. Без `-d` контейнер привязан к консоли.
- Данные теряются при удалении контейнера, а не при stop/start. Чтобы их сохранить, нужен volume `-v имя:путь` (для Postgres 18 путь `/var/lib/postgresql`).
- Сервер PostgreSQL хранит базы. Клиенты (pgAdmin, IDEA, Hibernate) подключаются к серверу по `хост:порт`, логину и паролю и работают с одной базой.
- Автоинкремент `id` — это sequence: `nextval` отдаёт значение и сдвигает счётчик (4 → два INSERT дают 4 и 5 → следующее 6).

### Урок 13. ORM, JPA, Hibernate
- ORM — подход: строки таблиц ↔ объекты. JPA — спецификация (аннотации и интерфейс EntityManager без реализации), Hibernate — её реализация поверх JDBC.
- Entity: @Entity, @Table, @Column, @Id, @GeneratedValue(IDENTITY) для PostgreSQL. Обязателен конструктор без параметров: Hibernate создаёт объект через него и заполняет поля рефлексией.
- Spring-конфиг: DataSource (подключение) → LocalContainerEntityManagerFactoryBean (+ HibernateJpaVendorAdapter, пакет с entity) → EntityManager с CRUD-методами persist/find/merge/remove.
- hbm2ddl.auto: create / create-drop / update — только для учёбы, могут сломать таблицы и данные.

### Урок 14. EntityManager и HQL
- EntityManagerFactory — фабрика (шаблон: DataSource, пакет entity, Hibernate), EntityManager — обёртка над одним соединением. После работы — close().
- Шаблон: try { begin → действия → commit } catch { rollback } finally { close }. Без commit изменения не попадут в БД; после rollback в id остаются «дыры» — это нормально.
- CRUD: persist (id проставляется в сам объект), find(Student.class, id), merge (обновление), remove (нужен объект, поэтому сначала find → лишний SELECT).
- HQL работает с entity и полями, а не с таблицами и колонками: UPDATE Student SET middleName = ... (без FROM в Hibernate 6+). createQuery → executeUpdate для UPDATE/DELETE, getResultList для SELECT; select s from Student s вместо *.

### Урок 15. Связи, @OneToOne, @JoinColumn
- Связи: OneToOne, OneToMany/ManyToOne (одна связь с двух сторон), ManyToMany (через промежуточную таблицу). FK всегда в зависимой (дочерней) таблице.
- Однонаправленная связь — поле только у одной сущности; двунаправленная — у обеих: @JoinColumn(name = "student_id") у владельца (Address), mappedBy = "student" у второй стороны. В БД пишется только сторона владельца.
- Удалить родителя, на которого ссылается FK, нельзя: сначала разорвать связь (setStudent(null)) или удалить дочернюю запись.
- cascade ставим на главной сущности (Student), не на зависимой. PERSIST/MERGE — каскадное сохранение и обновление, REMOVE — каскадное удаление, ALL — всё. В toString не включать поля связи с обеих сторон.

### Урок 16. @ManyToOne и @OneToMany
- @ManyToOne + @JoinColumn(name = "group_id") — у зависимой сущности (Student, «многие»), обязательна, даёт однонаправленную связь. FK лежит в таблице «многих».
- @OneToMany(mappedBy = "group") — у главной (Group), необязательна, делает связь двунаправленной. По умолчанию LAZY: студенты грузятся отдельным SELECT при обращении к списку.
- Метод-помощник addStudentToGroup: students.add(student) + student.setGroup(this) — без второго group_id будет null. Список инициализировать, иначе NPE.
- Enum по умолчанию хранится как порядковый номер — лучше @Enumerated(EnumType.STRING). cascade — только на главной стороне (Group); без каскада группу со студентами не удалить (FK).

### Урок 17. @ManyToMany и @JoinTable
- У студента много секций, у секции много студентов. FK нельзя положить ни в одну из двух таблиц, поэтому нужна третья, students_sections (student_id + section_id): одна строка = одна связь.
- @JoinTable: name — имя этой таблицы, joinColumns — FK на свой класс, inverseJoinColumns — FK на класс из списка.
- Двунаправленная связь: @JoinTable у одной стороны (владелец), mappedBy у второй. Если @JoinTable на обеих, в таблицу пишут обе стороны и возможны дубли.
- При удалении студента удаляются его строки в students_sections, а секции остаются. Каскад REMOVE в ManyToMany обычно не ставят: он удалит секции, в которые ходят и другие.

### Урок 18. Lazy и Eager
- EAGER — связанные объекты загружаются сразу вместе с основным. LAZY — отдельным SELECT при первом обращении.
- По умолчанию @OneToOne и @ManyToOne — EAGER, @OneToMany и @ManyToMany — LAZY. Меняется через fetch = FetchType.LAZY.
- LAZY работает, пока открыт EntityManager. Обращение к незагруженным данным после close() даёт LazyInitializationException.
- N+1: один запрос за списком и ещё по одному на каждый элемент. Решение — JOIN FETCH.