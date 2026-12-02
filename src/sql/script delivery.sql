
use master
go

--drop database SistemaDelivery

CREATE DATABASE SistemaDelivery;
GO

USE SistemaDelivery;
GO

-- =====================================================
-- 1. TABLA: Cliente
-- =====================================================

CREATE TABLE Cliente (
    IdCliente INT IDENTITY(1,1) PRIMARY KEY,
    Nombres VARCHAR(100) NOT NULL,
    Apellidos VARCHAR(100) NOT NULL,
    Telefono VARCHAR(20) NOT NULL,
    Direccion VARCHAR(200) NOT NULL
);
GO

-- =====================================================
-- 2. TABLA: Usuario
-- =====================================================

CREATE TABLE Usuario (
    IdUsuario INT IDENTITY(1,1) PRIMARY KEY,
    Username VARCHAR(50) NOT NULL UNIQUE,
    PasswordHash VARCHAR(255) NOT NULL,
    Rol VARCHAR(20) NOT NULL,
    IdCliente INT NULL,
    Activo BIT NOT NULL DEFAULT 1,

    CONSTRAINT FK_Usuario_Cliente
        FOREIGN KEY (IdCliente)
        REFERENCES Cliente(IdCliente),

    
    CONSTRAINT CK_Usuario_Rol
        CHECK (Rol IN ('CLIENTE', 'ADMINISTRADOR')),

    CONSTRAINT CK_Usuario_RolCliente
        CHECK (
            (Rol = 'CLIENTE' AND IdCliente IS NOT NULL)
            OR
            (Rol = 'ADMINISTRADOR' AND IdCliente IS NULL)
        )
);
GO

-- =====================================================
-- 3. TABLA: Producto
-- =====================================================

CREATE TABLE Producto (
    IdProducto INT IDENTITY(1,1) PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Descripcion VARCHAR(250) NULL,
    Precio DECIMAL(10,2) NOT NULL,
    Activo BIT NOT NULL DEFAULT 1,

    CONSTRAINT CK_Producto_Precio
        CHECK (Precio >= 0)
);
GO

-- =====================================================
-- 4. TABLA: EstadoPedido
-- =====================================================

CREATE TABLE EstadoPedido (
    IdEstado SMALLINT IDENTITY(1,1) PRIMARY KEY,
    Codigo VARCHAR(30) NOT NULL UNIQUE,
    Nombre VARCHAR(50) NOT NULL,
    Descripcion VARCHAR(150) NULL,
    Activo BIT NOT NULL DEFAULT 1,
    EsFinal BIT NOT NULL DEFAULT 0
);
GO

-- Estados iniciales del sistema

INSERT INTO EstadoPedido
    (Codigo, Nombre, Descripcion, EsFinal)
VALUES
    ('REGISTRADO', 'Registrado',
     'El pedido ha sido registrado.', 0),

    ('CONFIRMADO', 'Confirmado',
     'El pedido ha sido confirmado.', 0),

    ('EN_PREPARACION', 'En preparación',
     'El pedido está siendo preparado.', 0),

    ('EN_CAMINO', 'En camino',
     'El pedido salió para su entrega.', 0),

    ('ENTREGADO', 'Entregado',
     'El pedido fue entregado al cliente.', 1),

    ('CANCELADO', 'Cancelado',
     'El pedido fue cancelado.', 1);
GO

-- =====================================================
-- 4.1. TABLA: ModalidadEntrega
-- =====================================================

CREATE TABLE ModalidadEntrega (
    IdModalidad INT IDENTITY(1,1) PRIMARY KEY,
    Codigo VARCHAR(30) NOT NULL UNIQUE,
    Nombre VARCHAR(50) NOT NULL,
    Costo DECIMAL(10,2) NOT NULL,
    TiempoEstimadoMinutos INT NOT NULL,
    Activo BIT NOT NULL DEFAULT 1,

    CONSTRAINT CK_Modalidad_Costo CHECK (Costo >= 0),
    CONSTRAINT CK_Modalidad_Tiempo
        CHECK (TiempoEstimadoMinutos > 0)
);
GO

INSERT INTO ModalidadEntrega
    (Codigo, Nombre, Costo, TiempoEstimadoMinutos)
VALUES
    ('ESTANDAR', 'Entrega estándar', 5.00, 60),
    ('EXPRESS', 'Entrega express', 10.00, 25);
GO

-- =====================================================
-- 5. TABLA: Pedido
-- =====================================================

CREATE TABLE Pedido (
    IdPedido INT IDENTITY(1,1) PRIMARY KEY,
    Fecha DATETIME2 NOT NULL DEFAULT GETDATE(),
    IdCliente INT NOT NULL,
    IdEstado SMALLINT NOT NULL,

    -- Modalidad implementada en Java
    IdModalidad int NOT NULL,

    -- Valores aplicados al momento del pedido
    CostoEntrega DECIMAL(10,2) NOT NULL,
    TiempoEstimadoMinutos INT NOT NULL,

    CONSTRAINT FK_Pedido_Cliente
        FOREIGN KEY (IdCliente)
        REFERENCES Cliente(IdCliente),

    CONSTRAINT FK_Pedido_Estado
        FOREIGN KEY (IdEstado)
        REFERENCES EstadoPedido(IdEstado),

        CONSTRAINT FK_Pedido_Modalidad
    FOREIGN KEY (IdModalidad)
    REFERENCES ModalidadEntrega(IdModalidad),

    CONSTRAINT CK_Pedido_CostoEntrega
        CHECK (CostoEntrega >= 0),

    CONSTRAINT CK_Pedido_Tiempo
        CHECK (TiempoEstimadoMinutos > 0)

    
);
GO


-- =====================================================
-- 6. TABLA: DetallePedido
-- =====================================================

CREATE TABLE DetallePedido (
    IdDetalle INT IDENTITY(1,1) PRIMARY KEY,
    IdPedido INT NOT NULL,
    IdProducto INT NOT NULL,
    Cantidad INT NOT NULL,
    PrecioUnitario DECIMAL(10,2) NOT NULL,

    CONSTRAINT FK_DetallePedido_Pedido
        FOREIGN KEY (IdPedido)
        REFERENCES Pedido(IdPedido),

    CONSTRAINT FK_DetallePedido_Producto
        FOREIGN KEY (IdProducto)
        REFERENCES Producto(IdProducto),

    CONSTRAINT CK_DetallePedido_Cantidad
        CHECK (Cantidad > 0),

    CONSTRAINT CK_DetallePedido_Precio
        CHECK (PrecioUnitario >= 0),

    CONSTRAINT UQ_DetallePedido_Producto
        UNIQUE (IdPedido, IdProducto)
);
GO

-- =====================================================
-- 7. TABLA: HistorialEstadoPedido
-- =====================================================

CREATE TABLE HistorialEstadoPedido (
    IdHistorial INT IDENTITY(1,1) PRIMARY KEY,
    IdPedido INT NOT NULL,
    IdEstado SMALLINT NOT NULL,
    FechaCambio DATETIME2 NOT NULL DEFAULT GETDATE(),
    Observacion VARCHAR(250) NULL,

    CONSTRAINT FK_Historial_Pedido
        FOREIGN KEY (IdPedido)
        REFERENCES Pedido(IdPedido),

    CONSTRAINT FK_Historial_Estado
        FOREIGN KEY (IdEstado)
        REFERENCES EstadoPedido(IdEstado)
);
GO

-- =====================================================
-- ÍNDICES PARA CONSULTAS FRECUENTES
-- =====================================================

CREATE INDEX IX_Pedido_Cliente
ON Pedido(IdCliente);

CREATE INDEX IX_Pedido_Estado
ON Pedido(IdEstado);

CREATE INDEX IX_DetallePedido_Pedido
ON DetallePedido(IdPedido);

CREATE INDEX IX_HistorialEstadoPedido_Pedido
ON HistorialEstadoPedido(IdPedido);
GO



INSERT INTO ModalidadEntrega
    (Codigo, Nombre, Costo, TiempoEstimadoMinutos)
VALUES
    ('PRIORITARIA', 'Entrega prioritaria', 18.00, 30)
    GO

    INSERT INTO Usuario
    (Username, PasswordHash, Rol, IdCliente, Activo)
VALUES
    ('admin', 'PBKDF2$120000$1g9wihJWMyBXTs/dwZZ1oA==$kKc04lGvbMa+Wp9lU4RS4YlF4g9SyK5fRTx+BrdGzfM=', 'ADMINISTRADOR', NULL, 1);
    go
    