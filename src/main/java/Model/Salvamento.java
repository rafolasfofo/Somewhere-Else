package Model;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Salvamento {

    private static final Path ARQ = Path.of(
            System.getProperty("user.home"),
            ".somewhere-else",
            "partida.dat"
    );
    
    // ARQUIVAR PARTIDA FINALIZADA

public static void arquivarFinalizada()
        throws IOException {

    Files.move(

        ARQ,

        ARQ.resolveSibling(
            "ultima-finalizada.dat"
        ),

        StandardCopyOption.REPLACE_EXISTING
    );
}

    private Salvamento() {
    }

    // VERIFICAR SE EXISTE SALVAMENTO

    public static boolean existe() {

        return Files.isRegularFile(ARQ);
    }

    // SALVAR PARTIDA

    public static void salvar() throws IOException {

        Files.createDirectories(ARQ.getParent());

        Path tmp = ARQ.resolveSibling("partida.tmp");

        try (DataOutputStream s =
                new DataOutputStream(
                        Files.newOutputStream(tmp))) {

            // VERSÃO DO SALVAMENTO

            s.writeUTF("SE3");

s.writeUTF(Partida.codigo.toString());

s.writeUTF(Partida.jogador);

            // DIA ATUAL

            s.writeInt(Tempo.diaAtual);

            // INVENTÁRIO

            for (Inventario.Item i :
                    Inventario.Item.values()) {

                s.writeInt(Inventario.quantidade(i));
            }

            // MAPA DA FAZENDA

            for (String linha : Fazenda.getTerreno()) {

                s.writeUTF(linha);
            }

            // ESTRUTURAS RESTAURADAS

            for (Fazenda.Estrutura e :
                    Fazenda.Estrutura.values()) {

                s.writeBoolean(
                        Fazenda.restauradas.contains(e)
                );
            }

            // PLANTAÇÕES

            for (int i = 0;
                    i < Fazenda.getTotalCanteiros();
                    i++) {

                Canteiro c = Fazenda.getCanteiro(i);

                s.writeUTF(
                        c.cultivo == null
                        ? ""
                        : c.cultivo.name()
                );

                s.writeInt(c.diasCrescidos);

                s.writeBoolean(c.regado);
            }

            // ANIMAIS

            s.writeInt(Celeiro.tipos.size());

            for (int tipo : Celeiro.tipos) {

                s.writeInt(tipo);
            }

            // ESTATÍSTICAS E RECURSOS

            int[] dados = {

                Fazenda.capacidadeBalde,
                Fazenda.totalColheitas,
                Fazenda.alimentosProduzidos,

                Comercio.alimentosVendidos,
                Comercio.faturamentoTotal,

                Celeiro.limite,
                Celeiro.alimentados,
                Celeiro.felicidade,
                Celeiro.ovos,
                Celeiro.leite,
                Celeiro.la
            };

            for (int n : dados) {

                s.writeInt(n);
            }
            // SALVAR REGADOR APRIMORADO

s.writeBoolean(Fazenda.regadorMelhorado);

// SALVAR DADOS DA CASA

s.writeByte(14);

for (int quantidade : Casa.bau) {

    s.writeInt(quantidade);
}

s.writeUTF(Casa.diario);
        }

        // SUBSTITUIR O SALVAMENTO ANTERIOR

        try {

            Files.move(
                    tmp,
                    ARQ,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } catch (AtomicMoveNotSupportedException e) {

            Files.move(
                    tmp,
                    ARQ,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    // CARREGAR PARTIDA

    public static void carregar() throws IOException {

        try (DataInputStream s =
                new DataInputStream(
                        Files.newInputStream(ARQ))) {

           String versao = s.readUTF();

if (!versao.equals("SE1")
        && !versao.equals("SE2")
        && !versao.equals("SE3")) {

    throw new IOException(
            "Versão incompatível."
    );
}

java.util.UUID codigo = !versao.equals("SE1")
        ? java.util.UUID.fromString(s.readUTF())
        : java.util.UUID.randomUUID();

String jogador = versao.equals("SE3")
        ? s.readUTF()
        : "";

int dia = s.readInt();

            // INVENTÁRIO

            int[] itens =
                    new int[Inventario.Item.values().length];

            for (int i = 0; i < itens.length; i++) {

                itens[i] = s.readInt();
            }

            // MAPA

            String[] mapa =
                    Fazenda.getTerreno().clone();

            for (int i = 0; i < mapa.length; i++) {

                String linha = s.readUTF();

                if (linha.length() != mapa[i].length()) {

                    throw new IOException("Mapa inválido.");
                }

                mapa[i] = linha;
            }

            // RESTAURAÇÕES

            EnumSet<Fazenda.Estrutura> reformas =
                    EnumSet.noneOf(Fazenda.Estrutura.class);

            for (Fazenda.Estrutura e :
                    Fazenda.Estrutura.values()) {

                if (s.readBoolean()) {

                    reformas.add(e);
                }
            }

            // CANTEIROS

            Canteiro[] plantas =
                    new Canteiro[Fazenda.getTotalCanteiros()];

            for (int i = 0; i < plantas.length; i++) {

                Canteiro c = new Canteiro();

                String nome = s.readUTF();

                c.cultivo = nome.isEmpty()
                        ? null
                        : Cultivo.valueOf(nome);

                c.diasCrescidos = s.readInt();

                c.regado = s.readBoolean();

                plantas[i] = c;
            }

            // ANIMAIS

            int total = s.readInt();

            if (total < 0 || total > 6) {

                throw new IOException("Celeiro inválido.");
            }

            List<Integer> animais = new ArrayList<>();

            for (int i = 0; i < total; i++) {

                int tipo = s.readInt();

                if (tipo < 0 || tipo > 2) {

                    throw new IOException("Animal inválido.");
                }

                animais.add(tipo);
            }

            // ESTATÍSTICAS

            int[] d = new int[11];

            for (int i = 0; i < d.length; i++) {

                d[i] = s.readInt();
            }

           // CARREGAR REGADOR
// Salvamentos antigos começam sem a melhoria

// CARREGAR REGADOR

int valorRegador = s.read();

boolean regadorSalvo = valorRegador == 1;

// CARREGAR DADOS DA CASA

int marca = s.read();

int[] bauSalvo = new int[4];

String diarioSalvo = "";

if (marca == 14) {

    for (int i = 0; i < 4; i++) {

        bauSalvo[i] = s.readInt();

        if (bauSalvo[i] < 0) {

            throw new IOException("Baú inválido.");
        }
    }

    diarioSalvo = s.readUTF();

} else if (marca != -1) {

    throw new IOException("Versão inválida.");
}

// VALIDAR SALVAMENTO

if (valorRegador > 1
        || d[6] < 0
        || d[6] > total
        || s.read() != -1) {

    throw new IOException("Dados inválidos.");
}
        


            // APLICAR DADOS CARREGADOS

            Tempo.diaAtual = dia;
            Partida.codigo = codigo;
            Partida.jogador = jogador;

            Inventario.limpar();

            for (Inventario.Item i :
                    Inventario.Item.values()) {

                Inventario.adicionar(
                        i,
                        itens[i.ordinal()]
                );
            }

            System.arraycopy(
                    mapa, 0,
                    Fazenda.getTerreno(), 0,
                    mapa.length
            );

            Fazenda.restauradas.clear();

            Fazenda.restauradas.addAll(reformas);

            for (int i = 0; i < plantas.length; i++) {

                Canteiro c = Fazenda.getCanteiro(i);

                c.cultivo = plantas[i].cultivo;

                c.diasCrescidos =
                        plantas[i].diasCrescidos;

                c.regado = plantas[i].regado;
            }

            Celeiro.tipos.clear();

            Celeiro.tipos.addAll(animais);

            Fazenda.capacidadeBalde = d[0];

            Fazenda.totalColheitas = d[1];

            Fazenda.alimentosProduzidos = d[2];

            Comercio.alimentosVendidos = d[3];

            Comercio.faturamentoTotal = d[4];

            Celeiro.limite = d[5];

            Celeiro.alimentados = d[6];

            Celeiro.felicidade = d[7];

            Celeiro.ovos = d[8];

            Celeiro.leite = d[9];

            Celeiro.la = d[10];
            
            Fazenda.regadorMelhorado = regadorSalvo;
            
            Casa.bau = bauSalvo;

Casa.diario = diarioSalvo;
        }
    }
}