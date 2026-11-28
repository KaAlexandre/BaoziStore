package com.uninter.trabalhdevbackend.service;

import com.uninter.trabalhdevbackend.exception.BusinessRuleException;
import com.uninter.trabalhdevbackend.exception.ResourceNotFoundException;
import com.uninter.trabalhdevbackend.model.Pedido;
import com.uninter.trabalhdevbackend.model.Produto;
import com.uninter.trabalhdevbackend.repository.ClienteRepository;
import com.uninter.trabalhdevbackend.repository.PedidoRepository;
import com.uninter.trabalhdevbackend.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional
    public Pedido criar(Pedido pedido) {
        validarClienteEProduto(pedido.getClienteId(), pedido.getProdutoId());
        pedido.setId(null);
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o ID: " + id));
    }

    @Transactional
    public Pedido atualizar(Long id, Pedido dadosAtualizados) {
        Pedido pedidoExistente = buscarPorId(id);
        validarClienteEProduto(dadosAtualizados.getClienteId(), dadosAtualizados.getProdutoId());
        pedidoExistente.setClienteId(dadosAtualizados.getClienteId());
        pedidoExistente.setProdutoId(dadosAtualizados.getProdutoId());
        pedidoExistente.setQuantidade(dadosAtualizados.getQuantidade());
        return pedidoRepository.save(pedidoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Pedido pedidoExistente = buscarPorId(id);
        pedidoRepository.delete(pedidoExistente);
    }

    private void validarClienteEProduto(Long clienteId, Long produtoId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente não encontrado com o ID: " + clienteId);
        }
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + produtoId));
        if (!Boolean.TRUE.equals(produto.getEstoque())) {
            throw new BusinessRuleException("O produto de ID " + produtoId + " está fora de estoque.");
        }
    }
}
