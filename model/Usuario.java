package com.bitrx.sistemachamados.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> roles;

    @Enumerated(EnumType.STRING)
    private Empresa empresa;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<Modulo> modulos;

    private int tentativasFalha;
    private boolean bloqueado;

    private String secret2FA;
    private Boolean twoFactorEnabled = false;
    private LocalDateTime ultimo2FAVerificado;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<Permissao> permissoes;
}
