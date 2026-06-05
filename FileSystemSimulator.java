
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ==========================================
// ESTRUTURAS DE DADOS (Arquivos e Diretórios)
// ==========================================
abstract class SimNode {
    protected String name;

    public SimNode(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public abstract boolean isDirectory();
}

class SimFile extends SimNode {
    public SimFile(String name) {
        super(name);
    }
    
    @Override
    public boolean isDirectory() { return false; }
}

class SimDirectory extends SimNode {
    private List<SimNode> children;

    public SimDirectory(String name) {
        super(name);
        this.children = new ArrayList<>();
    }

    @Override
    public boolean isDirectory() { return true; }

    public List<SimNode> getChildren() { return children; }

    public void addNode(SimNode node) { children.add(node); }
    public void removeNode(SimNode node) { children.remove(node); }
    
    public SimNode findNode(String name) {
        for (SimNode node : children) {
            if (node.getName().equals(name)) return node;
        }
        return null;
    }
}

// ==========================================
// SISTEMA DE JOURNALING
// ==========================================
class Journal {
    private List<String> logQueue;

    public Journal() {
        this.logQueue = new ArrayList<>();
    }

    // Registra a intenção da operação ANTES dela ocorrer (Simulação de Write-Ahead Logging)
    public void writeLog(String operation) {
        String logEntry = "[JOURNAL] Operação registrada: " + operation;
        logQueue.add(logEntry);
        System.out.println(logEntry);
    }

    public void showLogs() {
        System.out.println("--- Histórico do Journal ---");
        for (String log : logQueue) {
            System.out.println(log);
        }
        System.out.println("----------------------------");
    }
}

// ==========================================
// SIMULADOR DO SISTEMA DE ARQUIVOS
// ==========================================
public class FileSystemSimulator {
    private SimDirectory root;
    private SimDirectory currentDirectory;
    private Journal journal;

    public FileSystemSimulator() {
        this.root = new SimDirectory("root");
        this.currentDirectory = root;
        this.journal = new Journal();
    }

    // --- OPERAÇÕES DE DIRETÓRIO ---

    public void createDirectory(String name) {
        journal.writeLog("CREATE_DIR " + name);
        if (currentDirectory.findNode(name) != null) {
            System.out.println("Erro: Já existe um arquivo/diretório com o nome '" + name + "'.");
            return;
        }
        currentDirectory.addNode(new SimDirectory(name));
        System.out.println("Diretório '" + name + "' criado com sucesso.");
    }

    public void deleteDirectory(String name) {
        journal.writeLog("DELETE_DIR " + name);
        SimNode node = currentDirectory.findNode(name);
        if (node != null && node.isDirectory()) {
            currentDirectory.removeNode(node);
            System.out.println("Diretório '" + name + "' apagado.");
        } else {
            System.out.println("Erro: Diretório não encontrado.");
        }
    }

    public void renameDirectory(String oldName, String newName) {
        journal.writeLog("RENAME_DIR " + oldName + " TO " + newName);
        SimNode node = currentDirectory.findNode(oldName);
        if (node != null && node.isDirectory()) {
            node.setName(newName);
            System.out.println("Diretório renomeado para '" + newName + "'.");
        } else {
            System.out.println("Erro: Diretório não encontrado.");
        }
    }

    public void listDirectory() {
        System.out.println("Conteúdo de /" + currentDirectory.getName() + ":");
        List<SimNode> children = currentDirectory.getChildren();
        if (children.isEmpty()) {
            System.out.println("  (vazio)");
            return;
        }
        for (SimNode node : children) {
            String type = node.isDirectory() ? "[DIR] " : "[FILE]";
            System.out.println("  " + type + " " + node.getName());
        }
    }

    // --- OPERAÇÕES DE ARQUIVOS ---

    // Método extra para criar arquivos (necessário para podermos manipular os arquivos depois)
    public void createFile(String name) {
        journal.writeLog("CREATE_FILE " + name);
        if (currentDirectory.findNode(name) != null) {
            System.out.println("Erro: Nome já existe.");
            return;
        }
        currentDirectory.addNode(new SimFile(name));
        System.out.println("Arquivo '" + name + "' criado.");
    }

    public void deleteFile(String name) {
        journal.writeLog("DELETE_FILE " + name);
        SimNode node = currentDirectory.findNode(name);
        if (node != null && !node.isDirectory()) {
            currentDirectory.removeNode(node);
            System.out.println("Arquivo '" + name + "' apagado.");
        } else {
            System.out.println("Erro: Arquivo não encontrado.");
        }
    }

    public void renameFile(String oldName, String newName) {
        journal.writeLog("RENAME_FILE " + oldName + " TO " + newName);
        SimNode node = currentDirectory.findNode(oldName);
        if (node != null && !node.isDirectory()) {
            node.setName(newName);
            System.out.println("Arquivo renomeado para '" + newName + "'.");
        } else {
            System.out.println("Erro: Arquivo não encontrado.");
        }
    }

    public void copyFile(String sourceName, String destName) {
        journal.writeLog("COPY_FILE " + sourceName + " TO " + destName);
        SimNode node = currentDirectory.findNode(sourceName);
        if (node != null && !node.isDirectory()) {
            if (currentDirectory.findNode(destName) != null) {
                System.out.println("Erro: Já existe um arquivo com o nome de destino.");
                return;
            }
            currentDirectory.addNode(new SimFile(destName));
            System.out.println("Arquivo '" + sourceName + "' copiado para '" + destName + "'.");
        } else {
            System.out.println("Erro: Arquivo de origem não encontrado.");
        }
    }

    // ==========================================
    // MÉTODO MAIN (Shell Interativo)
    // ==========================================
    public static void main(String[] args) {
        FileSystemSimulator fs = new FileSystemSimulator();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("==================================================");
        System.out.println(" Simulador de Sistema de Arquivos com Journaling");
        System.out.println("==================================================");
        System.out.println("Comandos disponíveis: ");
        System.out.println(" mkdir <nome>   - Criar diretório");
        System.out.println(" rmdir <nome>   - Apagar diretório");
        System.out.println(" rndir <a> <b>  - Renomear diretório de <a> para <b>");
        System.out.println(" touch <nome>   - Criar arquivo");
        System.out.println(" rm <nome>      - Apagar arquivo");
        System.out.println(" rn <a> <b>     - Renomear arquivo de <a> para <b>");
        System.out.println(" cp <a> <b>     - Copiar arquivo <a> para <b>");
        System.out.println(" ls             - Listar conteúdo do diretório atual");
        System.out.println(" log            - Mostrar histórico do Journaling");
        System.out.println(" exit           - Sair");
        System.out.println("==================================================\n");

        while (running) {
            System.out.print("root> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] tokens = input.split(" ");
            String command = tokens[0].toLowerCase();

            try {
                switch (command) {
                    case "mkdir":
                        fs.createDirectory(tokens[1]);
                        break;
                    case "rmdir":
                        fs.deleteDirectory(tokens[1]);
                        break;
                    case "rndir":
                        fs.renameDirectory(tokens[1], tokens[2]);
                        break;
                    case "touch":
                        fs.createFile(tokens[1]);
                        break;
                    case "rm":
                        fs.deleteFile(tokens[1]);
                        break;
                    case "rn":
                        fs.renameFile(tokens[1], tokens[2]);
                        break;
                    case "cp":
                        fs.copyFile(tokens[1], tokens[2]);
                        break;
                    case "ls":
                        fs.listDirectory();
                        break;
                    case "log":
                        fs.journal.showLogs();
                        break;
                    case "exit":
                        running = false;
                        System.out.println("Encerrando simulador...");
                        break;
                    default:
                        System.out.println("Comando desconhecido. Consulte a lista de comandos.");
                }
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("Erro de sintaxe. Faltam argumentos para o comando '" + command + "'.");
            }
        }
        scanner.close();
    }
}