package com.uninter.trabalhdevbackend.service;

import com.uninter.trabalhdevbackend.exception.ConflictException;
import com.uninter.trabalhdevbackend.exception.ResourceNotFoundException;
import com.uninter.trabalhdevbackend.model.Produto;
import com.uninter.trabalhdevbackend.repository.PedidoRepository;
import com.uninter.trabalhdevbackend.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional
    public Produto criar(Produto produto) {
        produto.setId(null);
        return produtoRepository.save(produto);
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com o ID: " + id));
    }

    @Transactional
    public Produto atualizar(Long id, Produto dadosAtualizados) {
        Produto produtoExistente = buscarPorId(id);
        produtoExistente.setNome(dadosAtualizados.getNome());
        produtoExistente.setPreco(dadosAtualizados.getPreco());
        produtoExistente.setEstoque(dadosAtualizados.getEstoque());
        return produtoRepository.save(produtoExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Produto produtoExistente = buscarPorId(id);
        if (pedidoRepository.existsByProdutoId(id)) {
            throw new ConflictException(
                    "Não é possível excluir o produto de ID " + id + " pois existem pedidos vinculados a ele.");
        }
        produtoRepository.delete(produtoExistente);
    }
}
