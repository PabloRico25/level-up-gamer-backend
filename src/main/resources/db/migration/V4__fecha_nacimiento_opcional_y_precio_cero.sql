-- Anexo 1: la fecha de nacimiento es opcional y el precio puede ser 0.
ALTER TABLE usuario MODIFY fecha_nacimiento DATE NULL;
ALTER TABLE producto DROP CHECK chk_producto_precio;
ALTER TABLE producto ADD CONSTRAINT chk_producto_precio CHECK (precio >= 0);
