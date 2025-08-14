package controller;

import model.Jogo;
import utils.JsonUtils;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BacklogController {
    private final List<Jogo> todosJogos;

    public BacklogController() {
        todosJogos = JsonUtils.carregarJogos();
    }

    public void adicionarJogo(Jogo jogo) {
        todosJogos.add(jogo);
        salvar();
    }

    public void removerJogo(Jogo jogo) {
        todosJogos.remove(jogo);
        salvar();
    }

    public void editarJogo(Jogo antigo, Jogo novo) {
        int index = todosJogos.indexOf(antigo);
        if (index != -1) {
            todosJogos.set(index, novo);
            salvar();
        }
    }

    public List<Jogo> getJogosPorPlataforma(String plataforma) {
        return todosJogos.stream()
                .filter(j -> j.getPlataforma().equalsIgnoreCase(plataforma))
                .collect(Collectors.toList());
    }

    public double getValorTotal(String plataforma) {
        return getJogosPorPlataforma(plataforma)
                .stream().mapToDouble(Jogo::getValorGasto).sum();
    }

    private void salvar() {
        todosJogos.sort(Comparator.comparing(Jogo::getNome));
        JsonUtils.salvarJogos(todosJogos);
    }
}
