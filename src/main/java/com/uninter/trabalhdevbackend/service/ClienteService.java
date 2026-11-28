package com.uninter.trabalhdevbackend.service;

import com.uninter.trabalhdevbackend.exception.ConflictException;
import com.uninter.trabalhdevbackend.exception.ResourceNotFoundException;
import com.uninter.trabalhdevbackend.model.Cliente;
import com.uninter.trabalhdevbackend.repository.ClienteRepository;
import com.uninter.trabalhdevbackend.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional
    public Cliente criar(Cliente cliente) {
        cliente.setId(null);
        return clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dadosAtualizados) {
        Cliente clienteExistente = buscarPorId(id);
        clienteExistente.setNome(dadosAtualizados.getNome());
        if (dadosAtualizados.getClienteDesde() != null) {
            clienteExistente.setClienteDesde(dadosAtualizados.getClienteDesde());
        }
        return clienteRepository.save(clienteExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Cliente clienteExistente = buscarPorId(id);
        if (pedidoRepository.existsByClienteId(id)) {
            throw new ConflictException(
                    "Não é possível excluir o cliente de ID " + id + " pois existem pedidos vinculados a ele.");
        }
        clienteRepository.delete(clienteExistente);
    }
}
