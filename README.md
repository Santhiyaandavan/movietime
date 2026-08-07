# movietime

NetBeans Java Swing movie ticket booking application backed by MySQL.

## Configuration

No credential is stored in the source tree. Settings are read by `DbConfig` in this order:
environment variable (e.g. `DB_PASSWORD`), JVM system property, `movietime.properties`
(path overridable with `MOVIETIME_CONFIG`), then a bundled classpath resource.

```
cp movietime.properties.example movietime.properties
```

Required keys: `db.user`, `db.password`, `admin.password.salt`, `admin.password.hash`
(`db.url` defaults to `jdbc:mysql://localhost:3306/movie`).

Generate the admin password salt/hash pair (PBKDF2-HMAC-SHA256):

```
java -cp build/classes movieticket_swingproject.AdminAuth '<password>'
```

The admin screens prompt for this password; without the two `admin.password.*` keys
admin access stays disabled.

## Dependencies

`mysql-connector-j` and `rs2xml` are referenced from `nbproject/project.properties`.
Keep the connector up to date and prefer a TLS-enabled `db.url`.
