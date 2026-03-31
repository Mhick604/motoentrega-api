package br.com.motoentrega.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist; 
import java.time.LocalTime;
import java.time.LocalDateTime; 

@Entity
public class Comanda {
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

    // --- Dados do Pedido ---
    private String controle;     
    private String numeroPedido; 
    private String origemPedido; 
    private boolean pedidoPago;  
    
    // --- Dados de Tempo e Prioridade  ---
    private LocalTime horaPrevistaEntrega; 
    private boolean isUrgente;             
    
    // O CARIMBO DE TEMPO AUTOMÁTICO DO SISTEMA
    private LocalDateTime dataHoraCriacao; 
    
    // --- Dados Financeiros ---
    private String formaPagamento; 
    private Double troco;          
    private Double valorPedido;
    private Double taxaEntrega;    
    private Double valorTotal;     

    // Controle de pagamento da Loja para o Motoboy
    private boolean repasseMotoboy = false; 

    // --- Dados do Cliente ---
    private String nomeCliente;    
    private String telefoneCliente;

    // --- Endereço Detalhado ---
    private String logradouro;     
    private String numero;         
    private String complemento;    
    private String bairro;         
    private String cidade;         
    private String cep;            
    private String referencia;     

    // --- Dados Calculados pelo App ---
    private Double distanciaEmKm;
    private Double consumoMedioEstimado;

    // NOVO: COORDENADAS PARA O MAPA
    private Double latitude;
    private Double longitude;

    public Comanda() {}

    @PrePersist
    protected void onCreate() {
        this.dataHoraCriacao = LocalDateTime.now(); 
    }

    // =========================================================
    // GETTERS E SETTERS
    // =========================================================
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

    public String getControle() { return controle; }
	public void setControle(String controle) { this.controle = controle; }

	public String getNumeroPedido() { return numeroPedido; }
	public void setNumeroPedido(String numeroPedido) { this.numeroPedido = numeroPedido; }

	public String getOrigemPedido() { return origemPedido; }
	public void setOrigemPedido(String origemPedido) { this.origemPedido = origemPedido; }

	public boolean isPedidoPago() { return pedidoPago; }
	public void setPedidoPago(boolean pedidoPago) { this.pedidoPago = pedidoPago; }

    public LocalTime getHoraPrevistaEntrega() { return horaPrevistaEntrega; }
	public void setHoraPrevistaEntrega(LocalTime horaPrevistaEntrega) { this.horaPrevistaEntrega = horaPrevistaEntrega; }

	public boolean isUrgente() { return isUrgente; }
	public void setUrgente(boolean isUrgente) { this.isUrgente = isUrgente; }

    public LocalDateTime getDataHoraCriacao() { return dataHoraCriacao; }
    public void setDataHoraCriacao(LocalDateTime dataHoraCriacao) { this.dataHoraCriacao = dataHoraCriacao; }

    public String getFormaPagamento() { return formaPagamento; }
	public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }

	public Double getTroco() { return troco; }
	public void setTroco(Double troco) { this.troco = troco; }

	public Double getValorPedido() { return valorPedido; }
	public void setValorPedido(Double valorPedido) { this.valorPedido = valorPedido; }

	public Double getTaxaEntrega() { return taxaEntrega; }
	public void setTaxaEntrega(Double taxaEntrega) { this.taxaEntrega = taxaEntrega; }

	public Double getValorTotal() { return valorTotal; }
	public void setValorTotal(Double valorTotal) { this.valorTotal = valorTotal; }

    public boolean isRepasseMotoboy() { return repasseMotoboy; }
    public void setRepasseMotoboy(boolean repasseMotoboy) { this.repasseMotoboy = repasseMotoboy; }

	public String getNomeCliente() { return nomeCliente; }
	public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }

	public String getTelefoneCliente() { return telefoneCliente; }
	public void setTelefoneCliente(String telefoneCliente) { this.telefoneCliente = telefoneCliente; }

	public String getLogradouro() { return logradouro; }
	public void setLogradouro(String logradouro) { this.logradouro = logradouro; }

	public String getNumero() { return numero; }
	public void setNumero(String numero) { this.numero = numero; }

	public String getComplemento() { return complemento; }
	public void setComplemento(String complemento) { this.complemento = complemento; }

	public String getBairro() { return bairro; }
	public void setBairro(String bairro) { this.bairro = bairro; }

	public String getCidade() { return cidade; }
	public void setCidade(String cidade) { this.cidade = cidade; }

	public String getCep() { return cep; }
	public void setCep(String cep) { this.cep = cep; }

    public String getReferencia() { return referencia; }
	public void setReferencia(String referencia) { this.referencia = referencia; }

	public Double getDistanciaEmKm() { return distanciaEmKm; }
	public void setDistanciaEmKm(Double distanciaEmKm) { this.distanciaEmKm = distanciaEmKm; }

	public Double getConsumoMedioEstimado() { return consumoMedioEstimado; }
	public void setConsumoMedioEstimado(Double consumoMedioEstimado) { this.consumoMedioEstimado = consumoMedioEstimado; }

    // GETTERS E SETTERS DO MAPA
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
}