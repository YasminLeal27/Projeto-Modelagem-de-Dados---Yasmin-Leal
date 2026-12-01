
import java.sql.*;
import java.util.Scanner;

// CLASSE DE PEÇAS

abstract class PecaUsinada {

    private int codigo;
    private String marca, aplicacao, tipo;
    private String identificacao, localizacao;
    private int quantidade;

    public PecaUsinada(int codigo, String marca, String aplicacao,
                       String tipo, String identificacao,
                       String localizacao, int quantidade) {

        this.codigo = codigo;
        this.marca = marca;
        this.aplicacao = aplicacao;
        this.tipo = tipo;
        this.identificacao = identificacao;
        this.localizacao = localizacao;
        this.quantidade = quantidade;
    }

    public int getCodigo() { return codigo; }
    public String getMarca() { return marca; }
    public String getAplicacao() { return aplicacao; }
    public String getTipo() { return tipo; }
    public String getIdentificacao() { return identificacao; }
    public String getLocalizacao() { return localizacao; }
    public int getQuantidade() { return quantidade; }

    public abstract void exibirInformacoes();
}


// TIPOS DE PEÇAS

class Pistao extends PecaUsinada {

    public Pistao(int codigo, String marca, String aplicacao,
                  String identificacao, String localizacao, int quantidade) {

        super(codigo, marca, aplicacao, "Pistao",
              identificacao, localizacao, quantidade);
    }

    public void exibirInformacoes() {
        System.out.println("\n--- PISTÃO ---");
        System.out.println("Código: " + getCodigo());
        System.out.println("Marca: " + getMarca());
        System.out.println("Aplicação: " + getAplicacao());
        System.out.println("Identificação: " + getIdentificacao());
        System.out.println("Localização: " + getLocalizacao());
        System.out.println("Quantidade: " + getQuantidade());
    }
}

class Camisa extends PecaUsinada {

    public Camisa(int codigo, String marca, String aplicacao,
                  String identificacao, String localizacao, int quantidade) {

        super(codigo, marca, aplicacao, "Camisa",
              identificacao, localizacao, quantidade);
    }

    public void exibirInformacoes() {
        System.out.println("\n--- CAMISA ---");
        System.out.println("Código: " + getCodigo());
        System.out.println("Marca: " + getMarca());
        System.out.println("Aplicação: " + getAplicacao());
        System.out.println("Identificação: " + getIdentificacao());
        System.out.println("Localização: " + getLocalizacao());
        System.out.println("Quantidade: " + getQuantidade());
    }
}

class Virabrequim extends PecaUsinada {

    public Virabrequim(int codigo, String marca, String aplicacao,
                       String identificacao, String localizacao, int quantidade) {

        super(codigo, marca, aplicacao, "Virabrequim",
              identificacao, localizacao, quantidade);
    }

    public void exibirInformacoes() {
        System.out.println("\n--- VIRABREQUIM ---");
        System.out.println("Código: " + getCodigo());
        System.out.println("Marca: " + getMarca());
        System.out.println("Aplicação: " + getAplicacao());
        System.out.println("Identificação: " + getIdentificacao());
        System.out.println("Localização: " + getLocalizacao());
        System.out.println("Quantidade: " + getQuantidade());
    }
}


// PROGRAMA PRINCIPAL

public class Main {

    static Scanner scanner = new Scanner(System.in);
    static Connection conexao;

    // SQL: conexão com o banco
    public static void conectar() throws SQLException {
        conexao = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/estoque_retifica",
            "root",
            "minha_senha"
        );
    }


    // CRIAR OBJETO A PARTIR DO BANCO

    public static PecaUsinada criarPeca(ResultSet rs)
            throws SQLException {

        int codigo = rs.getInt("id_lote");
        String marca = rs.getString("marca");
        String aplicacao = rs.getString("aplicacao");
        String tipo = rs.getString("tipo_peca");
        String identificacao = rs.getString("identificacao_bruto");
        String localizacao = rs.getString("localizacao");
        int quantidade = rs.getInt("quantidade_atual");

        if (tipo.equalsIgnoreCase("Pistao") ||
            tipo.equalsIgnoreCase("Pistão")) {
            return new Pistao(codigo, marca, aplicacao,
                    identificacao, localizacao, quantidade);
        }

        if (tipo.equalsIgnoreCase("Camisa")) {
            return new Camisa(codigo, marca, aplicacao,
                    identificacao, localizacao, quantidade);
        }

        if (tipo.equalsIgnoreCase("Virabrequim")) {
            return new Virabrequim(codigo, marca, aplicacao,
                    identificacao, localizacao, quantidade);
        }

        return null;
    }


    // SQL: CADASTRAR PEÇA

    public static void cadastrar() throws SQLException {

        System.out.print("Marca: ");
        String marca = scanner.nextLine();

        System.out.print("Aplicação: ");
        String aplicacao = scanner.nextLine();

        System.out.print("Tipo de peça: ");
        String tipo = scanner.nextLine();

        System.out.print("Identificação: ");
        String identificacao = scanner.nextLine();

        System.out.print("Localização: ");
        String localizacao = scanner.nextLine();

        System.out.print("Quantidade: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        String sql = "INSERT INTO lotes " +
            "(marca, aplicacao, tipo_peca, identificacao_bruto, " +
            "quantidade_atual, localizacao) VALUES (?, ?, ?, ?, ?, ?)";

        PreparedStatement comando = conexao.prepareStatement(sql);

        comando.setString(1, marca);
        comando.setString(2, aplicacao);
        comando.setString(3, tipo);
        comando.setString(4, identificacao);
        comando.setInt(5, quantidade);
        comando.setString(6, localizacao);

        comando.executeUpdate();
        comando.close();

        System.out.println("Peça cadastrada!");
    }


    // SQL: LISTAR PEÇAS

    public static void listar() throws SQLException {

        String sql = "SELECT * FROM lotes";

        PreparedStatement comando = conexao.prepareStatement(sql);
        ResultSet resultado = comando.executeQuery();

        while (resultado.next()) {

            PecaUsinada peca = criarPeca(resultado);

            if (peca != null) {
                peca.exibirInformacoes();
            }
        }

        resultado.close();
        comando.close();
    }


    // SQL: CONSULTAR PEÇA

    public static void consultar() throws SQLException {

        System.out.print("Código da peça: ");
        int codigo = Integer.parseInt(scanner.nextLine());

        String sql = "SELECT * FROM lotes WHERE id_lote = ?";

        PreparedStatement comando = conexao.prepareStatement(sql);
        comando.setInt(1, codigo);

        ResultSet resultado = comando.executeQuery();

        if (resultado.next()) {
            PecaUsinada peca = criarPeca(resultado);

            if (peca != null) {
                peca.exibirInformacoes();
            } else {
                System.out.println("Tipo de peça não reconhecido.");
            }
        } else {
            System.out.println("Peça não encontrada.");
        }

        resultado.close();
        comando.close();
    }


    // SQL: ENTRADA E SAÍDA DE ESTOQUE

    public static void movimentar(String tipo) throws SQLException {

        System.out.print("Código da peça: ");
        int codigo = Integer.parseInt(scanner.nextLine());

        System.out.print("Quantidade: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        if (quantidade <= 0) {
            System.out.println("Quantidade inválida.");
            return;
        }

        String sql;

        if (tipo.equals("ENTRADA")) {
            sql = "UPDATE lotes SET quantidade_atual = " +
                  "quantidade_atual + ? WHERE id_lote = ?";
        } else {
            sql = "UPDATE lotes SET quantidade_atual = " +
                  "quantidade_atual - ? WHERE id_lote = ? " +
                  "AND quantidade_atual >= ?";
        }

        conexao.setAutoCommit(false);

        try {

            PreparedStatement comando = conexao.prepareStatement(sql);

            comando.setInt(1, quantidade);
            comando.setInt(2, codigo);

            if (tipo.equals("SAIDA")) {
                comando.setInt(3, quantidade);
            }

            int resultado = comando.executeUpdate();
            comando.close();

            if (resultado == 0) {
                conexao.rollback();
                System.out.println("Peça não encontrada ou estoque insuficiente.");
                return;
            }

            // SQL: registrar movimentação
            String historico = "INSERT INTO movimentacoes " +
                "(id_lote, tipo_movimentacao, quantidade) VALUES (?, ?, ?)";

            PreparedStatement registro =
                conexao.prepareStatement(historico);

            registro.setInt(1, codigo);
            registro.setString(2, tipo);
            registro.setInt(3, quantidade);

            registro.executeUpdate();
            registro.close();

            conexao.commit();

            System.out.println("Movimentação realizada!");

        } catch (SQLException erro) {

            conexao.rollback();
            throw erro;

        } finally {
            conexao.setAutoCommit(true);
        }
    }


    // MENU PRINCIPAL

    public static void main(String[] args) {

        try {

            conectar();

            int opcao = -1;

            while (opcao != 0) {

                System.out.println("\n===== CONTROLE DE ESTOQUE =====");
                System.out.println("1 - Listar peças");
                System.out.println("2 - Adicionar estoque");
                System.out.println("3 - Retirar estoque");
                System.out.println("4 - Consultar peça");
                System.out.println("5 - Cadastrar peça");
                System.out.println("0 - Sair");

                System.out.print("Escolha: ");
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:
                        listar();
                        break;

                    case 2:
                        movimentar("ENTRADA");
                        break;

                    case 3:
                        movimentar("SAIDA");
                        break;

                    case 4:
                        consultar();
                        break;

                    case 5:
                        cadastrar();
                        break;

                    case 0:
                        System.out.println("Sistema encerrado.");
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }
            }

            conexao.close();
            scanner.close();

        } catch (Exception erro) {
            System.out.println("Erro: " + erro.getMessage());
        }
    }
}
