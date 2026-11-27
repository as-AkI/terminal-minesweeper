package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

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
        D_FLAG("ff"),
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
        // try {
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
                case Command.FIX -> execute(() -> fixCommand(Command.NONE),  (p0) -> fixCommand(convertCommand(p0)), null, command, paramList);
                case Command.OPEN -> executeAt((pos) -> sweeper.open(pos), command, paramList);
                case Command.FLAG -> executeAt((pos) -> sweeper.flag(pos), command, paramList);
                case Command.D_FLAG -> executeAt((pos) -> sweeper.dFlag(pos), command, paramList);
                case Command.DEDUCE -> executeAt(() -> sweeper.deduce(), (pos) -> sweeper.deduce(pos, 1), command, paramList);
                case Command.INFO -> executeAt(() -> sweeper.info(), (pos) -> sweeper.info(pos), command, paramList);
                case Command.END -> end(paramList);
                default -> printCommandErr(paramList);
            };
        // } catch (Exception e) {
        //     System.err.println(e);
        //     return false;
        // }
    }

    public boolean printCommandErr(List<String> paramList) {
        System.out.println("incorrect command! param: " + paramList);
        return false;
    }

    public boolean printCommandErr(Command command) {
        System.out.println("incorrect " + command + "!");
        return false;
    }

    public boolean end(List<String> paramList) {
        System.exit(0);
        return false;
    }

    public boolean execute(
        Supplier<Boolean> funcWith0param, 
        Function<String, Boolean> funcWith1param, 
        BiFunction<String, String, Boolean> funcWith2param, 
        Command command, List<String> paramList
    ) {
        return switch (paramList.size()) {
            case 0 -> handleNull(funcWith0param, command).get();
            case 1 -> handleNull(funcWith1param, command).apply(paramList.get(0));
            case 2 -> handleNull(funcWith2param, command).apply(paramList.get(0), paramList.get(1));
            default -> printCommandErr(command);
        };
    }

    public Supplier<Boolean> handleNull(Supplier<Boolean> f, Command command) {
        return f == null ? () -> printCommandErr(command) : f;
    }
    
    public Function<String, Boolean> handleNull(Function<String, Boolean> f, Command command) {
        return f == null ? (x) -> printCommandErr(command) : f;
    }

    public BiFunction<String, String, Boolean> handleNull(BiFunction<String, String, Boolean> f, Command command) {
        return f == null ? (x, y) -> printCommandErr(command) : f;
    }

    public boolean executeAt(Supplier<Boolean> f0, Function<Pos, Boolean> f1, Command command, List<String> paramList) {
        return execute(f0, (p0) -> f1.apply(new Pos(p0)), null, command, paramList);
    }

    public boolean executeAt(Function<Pos, Boolean> f1, Command command, List<String> paramList) {
        return executeAt(() -> fixCommand(command), f1, command, paramList);
    }
}
