# Diagramas

## Diagrama de clases

```mermaid
classDiagram
    direction LR

    class Paciente {
        -int id
        -String rut
        -String nombre
        -LocalDate fechaNacimiento
        -Prevision prevision
        -String telefono
        +calcularEdad(LocalDate fecha) int
    }

    class Medico {
        -int id
        -String nombre
        -String especialidad
        -PublicoMedico publico
        +atiendePediatria() boolean
        +atiendeAdultos() boolean
    }

    class Atencion {
        <<abstract>>
        -int id
        -Paciente paciente
        -Medico medico
        -LocalDateTime fechaHora
        -String motivo
        -EstadoAtencion estado
        +calcularPrecio() double
        +esPediatrica()* boolean
        #calcularSubtotal()* double
    }

    class AtencionPediatrica {
        -boolean controlNinoSano
        -boolean requiereVacuna
    }

    class AtencionAdulto {
        -boolean requiereExamen
        -boolean urgencia
    }

    class Prevision {
        <<enumeration>>
        FONASA
        ISAPRE
        PARTICULAR
    }

    class PublicoMedico {
        <<enumeration>>
        ADULTOS
        PEDIATRIA
        AMBOS
    }

    class EstadoAtencion {
        <<enumeration>>
        AGENDADA
        REALIZADA
        CANCELADA
    }

    class ValidadorRut {
        +esValido(String rut)$ boolean
        +normalizar(String rut)$ String
        +calcularDigitoVerificador(int numero)$ char
    }

    Atencion <|-- AtencionPediatrica
    Atencion <|-- AtencionAdulto
    Atencion --> "1" Paciente
    Atencion --> "1" Medico
    Atencion --> EstadoAtencion
    Paciente --> Prevision
    Paciente ..> ValidadorRut : usa
    Medico --> PublicoMedico
```

## Capas de la aplicación (MVC + DAO)

```mermaid
flowchart LR
    subgraph Vista
        V1[pacientes-view.fxml]
        V2[agendamiento-view.fxml]
    end
    subgraph Controlador
        C1[PacientesController]
        C2[AgendamientoController]
    end
    subgraph DAO
        F[FabricaDAO]
        D1[PacienteDAO]
        D2[MedicoDAO]
        D3[AtencionDAO]
    end
    BD[(MySQL vida_sana)]

    V1 --> C1
    V2 --> C2
    C1 --> D1
    C2 --> D1
    C2 --> D2
    C2 --> D3
    F -.entrega.-> D1 & D2 & D3
    D1 & D2 & D3 --> CX[ConexionBD] --> BD
```

## Modelo entidad-relación

```mermaid
erDiagram
    PREVISION ||--o{ PACIENTE : "tiene"
    PUBLICO_MEDICO ||--o{ MEDICO : "define"
    PACIENTE ||--o{ ATENCION : "recibe"
    MEDICO ||--o{ ATENCION : "realiza"
    TIPO_ATENCION ||--o{ ATENCION : "clasifica"
    ESTADO_ATENCION ||--o{ ATENCION : "marca"

    PREVISION {
        int id_prevision PK
        varchar nombre UK
    }
    PUBLICO_MEDICO {
        int id_publico PK
        varchar nombre UK
    }
    TIPO_ATENCION {
        int id_tipo PK
        varchar nombre UK
    }
    ESTADO_ATENCION {
        int id_estado PK
        varchar nombre UK
    }
    PACIENTE {
        int id PK
        varchar rut UK
        varchar nombre
        date fecha_nacimiento
        int id_prevision FK
        varchar telefono
    }
    MEDICO {
        int id PK
        varchar nombre
        varchar especialidad
        int id_publico FK
    }
    ATENCION {
        int id PK
        int id_paciente FK
        int id_medico FK
        int id_tipo FK
        int id_estado FK
        datetime fecha_hora
        varchar motivo
        boolean control_nino_sano
        boolean requiere_vacuna
        boolean requiere_examen
        boolean es_urgencia
    }
```
