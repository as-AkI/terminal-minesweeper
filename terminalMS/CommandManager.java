package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class CommandManager {

    private Command fixedCommand;

    public CommandManager() {
        fixedCommand = Command.NONE;
    }

    public Command getFixedCommand() {
        return fixedCommand;
    }

    public boolean fixCommand(Command fixedCommand) {
        this.fixedCommand = fixedCommand;
        return true;
    }

    static final int CHAR_OFFSET = 48;

    public enum Command {
        NONE,
        FIX,
        OPEN("o"),
        FLAG("f"),
        DEDUCE("d"),
        INFO,
        END;

        final String ABBR;

        Command(String abbr) {
            this.ABBR = abbr;
        }

        Command() {
            this.ABBR = "";
        }

        public String abbr() {
            return this.ABBR;
        }
    }

    public Command convertCommand(String raw) {
        Command[] list = Command.values();
        for (int i = 0; i < list.length; i++) {
            if (list[i].toString().equalsIgnoreCase(raw)
                    || list[i].abbr().toString().equalsIgnoreCase(raw)) {
                return list[i];
            }
        }
        return Command.NONE;
    }

    /** @return if succeeded */
    public boolean inputCommand(Sweeper sweeper) {
        try {
            if (this.getFixedCommand() != Command.NONE) {
                System.out.print(this.getFixedCommand() + " ");
            }

            String[] inputList = Main.scanner.nextLine().split(" +");

            Command command = convertCommand(inputList[0]);
            List<String> paramList = new ArrayList<String>();

            if (command != Command.NONE) {
                if (inputList.length > 1) {
                    for (int i = 1; i < inputList.length; i++) {
                        paramList.add(inputList[i]);
                    }
                }
            } else if (this.getFixedCommand() != Command.NONE) {
                command = this.getFixedCommand();
                for (int i = 0; i < inputList.length; i++) {
                    paramList.add(inputList[i]);
                }
            }

            return switch (command) {
                case Command.FIX -> fix(paramList);
                case Command.OPEN -> executeAt((pos) -> sweeper.open(pos), command, paramList);
                case Command.FLAG -> executeAt((pos) -> sweeper.flag(pos), command, paramList);
                case Command.DEDUCE -> executeAt((pos) -> sweeper.deduce(pos), command, paramList);
                case Command.INFO -> info(paramList, sweeper);
                case Command.END -> end(paramList);
                default -> printCommandErr(paramList);
            };
        } catch (Exception e) {
            System.err.println(e);
            return false;
        }
    }

    public boolean printCommandErr(List<String> paramList) {
        System.out.println("incorrect command! param: " + paramList);
        return false;
    }

    public boolean printCommandErr(Command command) {
        System.out.println("incorrect " + command + "!");
        return false;
    }

    public boolean fix(List<String> paramList) {
        return switch (paramList.size()) {
            case 0 -> fixCommand(Command.NONE);
            case 1 -> fixCommand(convertCommand(paramList.get(0)));
            default -> printCommandErr(Command.FIX);
        };
    }

    public boolean info(List<String> paramList, Sweeper sweeper) {
        return switch (paramList.size()) {
            case 0 -> sweeper.info();
            case 1 -> sweeper.info(new Pos(paramList.get(0)));
            default -> printCommandErr(Command.INFO);
        };
    }

    public boolean end(List<String> paramList) {
        System.exit(0);
        return false;
    }

    public boolean executeAt(Function<Pos, Boolean> execute, Command command, List<String> paramList) {
        return switch (paramList.size()) {
            case 0 -> fixCommand(command);
            case 1 -> execute.apply(new Pos(paramList.get(0)));
            default -> printCommandErr(command);
        };
    }
}
