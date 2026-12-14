package br.unifei.karakara.config;

import br.unifei.karakara.entity.Obra;
import br.unifei.karakara.entity.TipoObra;
import br.unifei.karakara.repository.ObraRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static br.unifei.karakara.entity.TipoObra.*;

/** Incorpora novos títulos ao catálogo sem recriar as obras existentes. */
@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {

    private record ChaveObra(TipoObra tipo, int ano, String titulo) {
        static ChaveObra de(Obra obra) {
            return new ChaveObra(obra.getTipo(), obra.getAno(), obra.getTitulo());
        }
    }

    private final ObraRepository obras;

    public DataSeeder(ObraRepository obras) {
        this.obras = obras;
    }

    @Override
    @Transactional
    public void run(String... args) {
        var cadastradas = new HashSet<ChaveObra>();
        var alteracoes = new ArrayList<Obra>();
        for (Obra obra : obras.findAll()) {
            cadastradas.add(ChaveObra.de(obra));
            if (CapasIniciais.preencher(obra)) alteracoes.add(obra);
        }
        for (Obra obra : catalogoInicial()) {
            if (cadastradas.add(ChaveObra.de(obra))) alteracoes.add(obra);
        }
        if (!alteracoes.isEmpty()) obras.saveAll(alteracoes);
    }

    private static List<Obra> catalogoInicial() {
        return List.of(
            // As quatro primeiras alimentam os destaques da página inicial.
            o("Cidade de Deus", FILME, 2002, "Fernando Meirelles", "Crime, Drama",
              "Duas trajetórias opostas crescem na favela carioca da Cidade de Deus entre as décadas de 1960 e 1980: a de um jovem que sonha ser fotógrafo e a de um menino que se torna chefe do tráfico."),
            o("Grande Sertão: Veredas", LIVRO, 1956, "João Guimarães Rosa", "Romance",
              "Na voz do ex-jagunço Riobaldo, a narrativa percorre o sertão de Minas Gerais entre bandos armados, pactos e um amor impossível, num dos livros mais inventivos da língua portuguesa."),
            o("Construção", ALBUM, 1971, "Chico Buarque", "MPB",
              "Álbum de Chico Buarque que reúne a faixa-título, de arranjo de Rogério Duprat, e canções como \"Cotidiano\" e \"Deus lhe pague\"."),
            o("Central do Brasil", FILME, 1998, "Walter Salles", "Drama",
              "Uma ex-professora que escreve cartas para analfabetos na estação do Rio de Janeiro cruza o país com um menino em busca do pai dele."),

            o("O Auto da Compadecida", FILME, 2000, "Guel Arraes", "Comédia",
              "Adaptação da peça de Ariano Suassuna: os espertalhões João Grilo e Chicó aprontam no sertão nordestino e acabam em julgamento diante de Jesus, do diabo e de Nossa Senhora."),
            o("Tropa de Elite", FILME, 2007, "José Padilha", "Ação, Crime",
              "O capitão Nascimento, do BOPE, precisa encontrar um sucessor enquanto se prepara para uma operação nos morros do Rio de Janeiro."),
            o("Que Horas Ela Volta?", FILME, 2015, "Anna Muylaert", "Drama",
              "Val, empregada doméstica em uma casa de classe alta em São Paulo, vê as fronteiras entre patrões e empregados serem abaladas pela chegada da filha."),
            o("Aquarius", FILME, 2016, "Kleber Mendonça Filho", "Drama",
              "Clara, crítica musical aposentada, resiste a vender seu apartamento em um prédio de Recife cobiçado por uma construtora."),
            o("Bacurau", FILME, 2019, "Kleber Mendonça Filho e Juliano Dornelles", "Suspense, Faroeste",
              "Após a morte da matriarca, os moradores de uma pequena cidade do sertão percebem que a comunidade desapareceu dos mapas e passa a ser ameaçada."),
            o("Ainda Estou Aqui", FILME, 2024, "Walter Salles", "Drama, Biografia",
              "Baseado no livro de Marcelo Rubens Paiva, acompanha Eunice Paiva e a família após o desaparecimento do ex-deputado Rubens Paiva durante a ditadura militar."),
            o("Pixote: A Lei do Mais Fraco", FILME, 1981, "Hector Babenco", "Drama",
              "Meninos internados em um reformatório de São Paulo fogem e passam a viver de pequenos crimes nas ruas."),
            o("Deus e o Diabo na Terra do Sol", FILME, 1964, "Glauber Rocha", "Drama",
              "Um vaqueiro foge para o sertão e se vê entre um beato messiânico e um cangaceiro, em um dos marcos do Cinema Novo."),

            o("3%", SERIE, 2016, "Pedro Aguilera", "Ficção científica",
              "Em um futuro distópico, jovens de 20 anos disputam um rigoroso processo seletivo para viver no Maralto, lado próspero da sociedade."),
            o("Cidade Invisível", SERIE, 2021, "Carlos Saldanha", "Fantasia",
              "Um policial ambiental investiga a morte de uma mulher e descobre que figuras do folclore brasileiro vivem escondidas entre os humanos."),
            o("Sob Pressão", SERIE, 2017, "TV Globo", "Drama médico",
              "O cotidiano de médicos e enfermeiros de um hospital público do Rio de Janeiro, em meio a falta de recursos e dilemas éticos."),
            o("A Grande Família", SERIE, 2001, "TV Globo", "Comédia",
              "Humor sobre o dia a dia de uma família de classe média carioca e seus vizinhos."),
            o("Castelo Rá-Tim-Bum", SERIE, 1994, "TV Cultura", "Infantil",
              "O jovem Nino mora com o tio Victor em um castelo cheio de personagens e quartos mágicos, em uma produção educativa da TV Cultura."),

            o("Dom Casmurro", LIVRO, 1899, "Machado de Assis", "Romance",
              "Bentinho conta sua vida e a dúvida que o consome sobre a fidelidade de Capitu, em um dos romances mais discutidos da literatura brasileira."),
            o("Memórias Póstumas de Brás Cubas", LIVRO, 1881, "Machado de Assis", "Romance",
              "Brás Cubas narra sua vida depois de morto, com ironia e digressões que inauguram o Realismo no Brasil."),
            o("Vidas Secas", LIVRO, 1938, "Graciliano Ramos", "Romance",
              "A família do vaqueiro Fabiano atravessa o sertão em fuga da seca, em prosa econômica e seca como a paisagem."),
            o("Capitães da Areia", LIVRO, 1937, "Jorge Amado", "Romance",
              "Um bando de meninos de rua vive em um trapiche abandonado em Salvador, entre a solidariedade e a violência."),
            o("A Hora da Estrela", LIVRO, 1977, "Clarice Lispector", "Romance",
              "O narrador Rodrigo S.M. conta a história de Macabéa, datilógrafa nordestina que vive em condições modestas no Rio de Janeiro."),
            o("Macunaíma", LIVRO, 1928, "Mário de Andrade", "Rapsódia",
              "O \"herói sem nenhum caráter\" deixa a floresta rumo a São Paulo em busca de um amuleto, em obra central do Modernismo."),
            o("Quarto de Despejo", LIVRO, 1960, "Carolina Maria de Jesus", "Diário",
              "Diário de uma catadora que vive na favela do Canindé, em São Paulo, e registra a fome e a vida cotidiana."),
            o("Torto Arado", LIVRO, 2019, "Itamar Vieira Junior", "Romance",
              "Duas irmãs crescem em uma fazenda na Chapada Diamantina e têm a vida marcada por um acidente na infância e pela luta pela terra."),

            o("Tropicália ou Panis et Circencis", ALBUM, 1968, "Vários artistas", "Tropicália",
              "Álbum-manifesto do movimento tropicalista, com Gilberto Gil, Caetano Veloso, Gal Costa, Os Mutantes, Tom Zé e Nara Leão."),
            o("Acabou Chorare", ALBUM, 1972, "Novos Baianos", "MPB, Rock",
              "Disco do grupo baiano que mistura samba, choro e rock, com canções como \"Besta é Tu\" e \"Preta Pretinha\"."),
            o("Clube da Esquina", ALBUM, 1972, "Milton Nascimento e Lô Borges", "MPB",
              "Álbum duplo que reúne a turma mineira do Clube da Esquina em canções que unem melodia, harmonia sofisticada e violões."),
            o("Elis & Tom", ALBUM, 1974, "Elis Regina e Antonio Carlos Jobim", "Bossa nova, MPB",
              "Encontro de Elis Regina e Tom Jobim, gravado em Los Angeles, com standards da bossa nova."),
            o("Da Lama ao Caos", ALBUM, 1994, "Chico Science & Nação Zumbi", "Manguebeat",
              "Estreia da Nação Zumbi, que mistura maracatu, rock e música eletrônica e firma o movimento manguebeat pernambucano."),
            o("Refavela", ALBUM, 1977, "Gilberto Gil", "MPB",
              "Disco de Gilberto Gil que dialoga com a música negra brasileira e internacional após uma viagem à Nigéria."),
            o("Secos & Molhados", ALBUM, 1973, "Secos & Molhados", "Rock, MPB",
              "Primeiro disco do grupo liderado por Ney Matogrosso, com poemas musicados e visual teatral."),

            o("O Som ao Redor", FILME, 2012, "Kleber Mendonça Filho", "Drama",
              "A chegada de um grupo de segurança particular altera a rotina dos moradores de uma rua de classe média do Recife."),
            o("Hoje Eu Quero Voltar Sozinho", FILME, 2014, "Daniel Ribeiro", "Drama, Romance",
              "Leonardo, um adolescente cego, busca mais independência e repensa seus afetos quando um novo colega chega à escola."),
            o("Estômago", FILME, 2007, "Marcos Jorge", "Drama, Comédia",
              "Raimundo Nonato descobre que seu talento para cozinhar pode mudar sua posição tanto fora quanto dentro da prisão."),

            o("Sintonia", SERIE, 2019, "KondZilla, Felipe Braga e Guilherme Quintella", "Drama",
              "Três amigos de uma periferia paulistana seguem caminhos ligados à música, à religião e ao crime."),
            o("Bom Dia, Verônica", SERIE, 2020, "Raphael Montes", "Suspense, Policial",
              "Uma escrivã da polícia investiga casos de violência e descobre que ajudar as vítimas pode colocá-la em risco."),
            o("Coisa Mais Linda", SERIE, 2019, "Heather Roth e Giuliano Cedroni", "Drama, Música",
              "No Rio de Janeiro dos anos 1950, Malu decide abrir um clube de bossa nova e construir uma vida independente."),

            o("O Avesso da Pele", LIVRO, 2020, "Jeferson Tenório", "Romance",
              "Após a morte do pai, Pedro reconstrói a história da família e revisita as marcas do racismo em suas vidas."),
            o("Nove Noites", LIVRO, 2002, "Bernardo Carvalho", "Romance",
              "Um narrador investiga a morte do antropólogo Buell Quain e tenta recompor sua passagem pelo Brasil."),
            o("Ponciá Vicêncio", LIVRO, 2003, "Conceição Evaristo", "Romance",
              "Ponciá deixa a comunidade onde cresceu e tenta reconstruir na cidade os laços com sua família e sua história."),

            o("A Tábua de Esmeralda", ALBUM, 1974, "Jorge Ben", "Samba-rock, MPB",
              "Jorge Ben reúne referências à alquimia e à espiritualidade em canções conduzidas pelo violão e pela percussão."),
            o("África Brasil", ALBUM, 1976, "Jorge Ben", "Samba-rock, Funk",
              "O disco aproxima samba e funk com guitarra elétrica em faixas como Ponta de Lança Africano e Taj Mahal."),
            o("Sobrevivendo no Inferno", ALBUM, 1997, "Racionais MC's", "Rap, Hip-hop",
              "O grupo paulista narra experiências da periferia e da prisão, incluindo a faixa Diário de um Detento.")
        );
    }

    private static Obra o(String titulo, TipoObra tipo, int ano, String criador, String genero, String sinopse) {
        Obra obra = new Obra(titulo, tipo, ano, criador, genero, sinopse);
        CapasIniciais.preencher(obra);
        return obra;
    }
}
