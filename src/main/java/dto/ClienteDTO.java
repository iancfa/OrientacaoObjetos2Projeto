package dto;

import java.time.LocalDate;

public class ClienteDTO {
    private int codigo;
    private String nomeCompleto;
    private String cpf;
    private String telefone;
    private String email;
    private LocalDate dataNascimento;

    public ClienteDTO() {
    }

    public ClienteDTO(int codigo, String nomeCompleto, String cpf, String telefone, String email, LocalDate dataNascimento) {
        this.codigo = codigo;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
        this.dataNascimento = dataNascimento;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    @Override
    public String toString() {
        return codigo + " - " + nomeCompleto + " (" + cpf + ")";
    }
}
