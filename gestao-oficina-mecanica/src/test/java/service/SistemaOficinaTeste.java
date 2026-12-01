package service;

import dto.ClienteDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.PecaDTO;
import dto.ResultadoOperacaoDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.FormaPagamento;
import enums.SituacaoOS;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import threads.MonitoramentoOSListener;
import threads.MonitoramentoOSThread;
import threads.RelogioListener;
import threads.RelogioThread;

public class SistemaOficinaTeste {
    public static void main(String[] args) {
        System.out.println("=== TESTE DE INTEGRACAO DO SISTEMA (PADRAO AULAS UTFPR) ===");

        SistemaService sistemaService = new SistemaService();
        LogService logService = new LogService();
        if (!sistemaService.testarConexaoBancoDados()) {
            System.err.println("FALHA: Verifique o XAMPP e o arquivo ./resources/database.properties.");
            return;
        }
        System.out.println("[OK] Conexão via BancoDados estabelecida!");

        ClienteService clienteService = new ClienteService();
        VeiculoService veiculoService = new VeiculoService();
        MecanicoService mecanicoService = new MecanicoService();
        ServicoService servicoService = new ServicoService();
        PecaService pecaService = new PecaService();
        OrdemServicoService osService = new OrdemServicoService();
        PagamentoService pagamentoService = new PagamentoService();
        RelatorioService relatorioService = new RelatorioService();

        String sufixo = String.valueOf(System.currentTimeMillis() % 10000);
        String digitos = sufixo.length() >= 2 ? sufixo.substring(0, 2) : "0" + sufixo;

        ClienteDTO cliente = new ClienteDTO();
        cliente.setNomeCompleto("João da Silva Teste");
        cliente.setCpf("111.222.333-" + digitos);
        cliente.setTelefone("(42) 99999-0000");
        cliente.setEmail("joao@teste.com");
        cliente.setDataNascimento(LocalDate.of(1990, 5, 15));
        ResultadoOperacaoDTO<ClienteDTO> resCliente = clienteService.cadastrar(cliente);
        System.out.println("[Cliente] " + resCliente.getMensagem());
        if (!resCliente.isSucesso()) {
            return;
        }

        VeiculoDTO veiculo = new VeiculoDTO();
        veiculo.setCliente(cliente);
        veiculo.setPlaca("ABC" + sufixo);
        veiculo.setMarca("Volkswagen");
        veiculo.setModelo("Gol 1.6");
        veiculo.setAnoFabricacao(2020);
        veiculo.setCor("Prata");
        veiculo.setQuilometragemAtual(45000);
        ResultadoOperacaoDTO<VeiculoDTO> resVeiculo = veiculoService.cadastrar(veiculo);
        System.out.println("[Veículo] " + resVeiculo.getMensagem());
        if (!resVeiculo.isSucesso()) {
            return;
        }

        MecanicoDTO mecanico = new MecanicoDTO();
        mecanico.setNomeCompleto("Carlos Mecânico");
        mecanico.setCpf("444.555.666-" + digitos);
        mecanico.setTelefone("(42) 98888-1111");
        mecanico.setEspecialidade("Motor e Câmbio");
        mecanico.setDataContratacao(LocalDate.of(2022, 1, 10));
        ResultadoOperacaoDTO<MecanicoDTO> resMec = mecanicoService.cadastrar(mecanico);
        System.out.println("[Mecânico] " + resMec.getMensagem());

        ServicoDTO servico = new ServicoDTO();
        servico.setNome("Troca de Óleo e Filtros");
        servico.setDescricao("Troca completa de óleo sintético e filtro");
        servico.setValorMaoObra(new BigDecimal("120.00"));
        servico.setTempoEstimadoMinutos(45);
        System.out.println("[Serviço] " + servicoService.cadastrar(servico).getMensagem());

        PecaDTO peca = new PecaDTO();
        peca.setNome("Óleo 5W30 Sintético");
        peca.setDescricao("Litro de óleo sintético 5W30");
        peca.setFabricante("Mobil");
        peca.setPrecoUnitario(new BigDecimal("45.00"));
        peca.setQuantidadeDisponivel(10);
        System.out.println("[Peça] " + pecaService.cadastrar(peca).getMensagem());

        OrdemServicoDTO os = new OrdemServicoDTO();
        os.setCliente(cliente);
        os.setVeiculo(veiculo);
        os.setDataEntrada(LocalDateTime.now());
        os.setQuilometragemVeiculo(45200);
        os.setDescricaoProblema("Revisão periódica de óleo");
        os.setDiagnosticoInicial("Troca padrão necessária");
        os.setObservacoes("Cliente aguarda no local");
        ResultadoOperacaoDTO<OrdemServicoDTO> resOS = osService.abrirOrdemServico(os);
        System.out.println("[OS] " + resOS.getMensagem());

        int codOS = resOS.getDados().getCodigo();
        System.out.println("[OS + Serviço] " + osService.adicionarServico(codOS, servico.getCodigo()).getMensagem());
        System.out.println("[OS + Peça] " + osService.adicionarPeca(codOS, peca.getCodigo(), 4).getMensagem());
        System.out.println("[OS + Mecânico] " + osService.atribuirMecanico(codOS, mecanico.getCodigo()).getMensagem());
        System.out.println("[OS -> EM_EXECUCAO] " + osService.atualizarSituacao(codOS, SituacaoOS.EM_EXECUCAO, "Iniciado atendimento").getMensagem());
        System.out.println("[OS -> CONCLUIDA] " + osService.atualizarSituacao(codOS, SituacaoOS.CONCLUIDA, "Revisão finalizada").getMensagem());

        PagamentoDTO p1 = new PagamentoDTO();
        p1.setOrdemServico(resOS.getDados());
        p1.setValorPago(new BigDecimal("100.00"));
        p1.setFormaPagamento(FormaPagamento.PIX);
        System.out.println("[Pagamento 1] " + pagamentoService.registrarPagamento(p1).getMensagem());

        PagamentoDTO p2 = new PagamentoDTO();
        p2.setOrdemServico(resOS.getDados());
        p2.setValorPago(new BigDecimal("200.00"));
        p2.setFormaPagamento(FormaPagamento.CARTAO_DEBITO);
        System.out.println("[Pagamento 2] " + pagamentoService.registrarPagamento(p2).getMensagem());

        ResultadoOperacaoDTO<List<OrdemServicoDTO>> relOS = relatorioService.gerarRelatorioOrdensServico(
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), null);
        ResultadoOperacaoDTO<File> resXls = relatorioService.exportarOrdensServicoXls(
                new File("relatorio_teste_os.xls"), relOS.getDados());
        System.out.println("[Relatório XLS] " + resXls.getMensagem());
        System.out.println("[Log em disco] " + logService.obterCaminhoAbsolutoLog());

        RelogioThread relogio = new RelogioThread(new RelogioListener() {
            @Override
            public void aoAtualizarHorario(String dataHoraFormatada) {
                System.out.println("[Thread Relógio] " + dataHoraFormatada);
            }
        });

        MonitoramentoOSThread monitor = new MonitoramentoOSThread(new MonitoramentoOSListener() {
            @Override
            public void aoAtualizarOrdensAtrasadas(List<OrdemServicoDTO> ordensAtrasadas) {
                System.out.println("[Thread Monitoramento] OS atrasadas encontradas: " + ordensAtrasadas.size());
            }
        }, 2000L);

        relogio.start();
        monitor.start();

        try {
            Thread.sleep(2500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        relogio.encerrar();
        monitor.encerrar();
        System.out.println("=== TESTE FINALIZADO COM SUCESSO! ===");
    }
}
