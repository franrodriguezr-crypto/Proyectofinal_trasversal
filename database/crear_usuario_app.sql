CREATE USER IF NOT EXISTS 'tecnorescate_app'@'localhost'
IDENTIFIED BY 'contrasena_user';

GRANT SELECT, INSERT, UPDATE, DELETE
      ON tecnorescate.*
          TO 'tecnorescate_app'@'localhost';
SHOW GRANTS FOR 'tecnorescate_app'@'localhost';