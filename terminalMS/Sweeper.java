package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import terminalMS.Tile.Content;
import terminalMS.Tile.State;

public class Sweeper {
    private final Land land;

    Sweeper(Land land) {
        this.land = land;
    }

    public Land getLand() {
        return land;
    }

    public boolean open(Pos pos, boolean sweepStart) {
        if (sweepStart && !land.isGenCompleted()) {
            land.genDetail(pos);
        }

        boolean aroundSafe;
        if (!land.isIncluded(pos)) {
            System.err.println("Land open: not included!" + "(" + pos.x() + "," + pos.y() + ")");
        }

        Tile target = land.get(pos);

        if (target.getState() == State.HIDE) {
            target.setState(State.OPEN);
            aroundSafe = (target.getDetec() == 0);
        } else {
            // consider flag
            aroundSafe = (target.getDetec() - land.count(State.FLAG, pos, 1, true)
                    - 2 * land.count(State.D_FLAG, pos, 1, true) == 0);
        }

        if (target.getContent() == Content.SAFE && aroundSafe) {
            for (Pos ePos : pos.getAround(1, false)) {
                if (land.isIncluded(ePos) && land.get(ePos).getState() == State.HIDE) {
                    open(ePos);
                }
            }

            return true;
        }

        return false;
    }

    public boolean open(Pos pos) {
        return open(pos, true);
    }

    public boolean flag(Pos pos) {
        if (land.isIncluded(pos)) {
            Tile target = land.get(pos);
            switch (target.getState()) {
                case State.HIDE:
                    target.setState(State.FLAG);
                    return true;

                case State.FLAG:
                    target.setState(State.HIDE);
                    return true;

                case State.OPEN:
                    Set<Pos> posSet = land.keySet((p) -> land.get(p).getState() != State.OPEN, pos.getAround(1, false));

                    if (land.get(pos).getDetec() == posSet.size()) {
                        for (Pos ePos : posSet) {
                            flag(ePos);
                        }

                        return true;
                    }

                default:
                    return false;
            }
        }
        return false;
    }

    public boolean dFlag(Pos pos) {
        if (land.isIncluded(pos)) {
            Tile target = land.get(pos);
            switch (target.getState()) {
                case State.HIDE:
                    target.setState(State.D_FLAG);
                    return true;

                case State.D_FLAG:
                    target.setState(State.HIDE);
                    return true;

                default:
                    return false;
            }
        }
        return false;
    }

    public boolean info(Pos pos) {
        if (land.isIncluded(pos)) {
            Tile target = land.get(pos);
            System.out.println(
                    "pos:" + pos +
                            ", state:" + target.getState() +
                            ", content:" + target.getContent() +
                            ", detec:" + target.getDetec());
            return true;
        }
        return false;
    }

    public boolean info() {
        System.out.println("seed:" + land.getSeed());
        return true;
    }

    public boolean deduce(Pos pos, int range) {
        // if (range == 1 && deduce(pos)) {
        // return true;
        // }

        Land deduLand = new Land();

        for (Pos ePos : pos.getAround(range + 1, true)) {
            Content copyC = null;
            if (land.isIncluded(ePos)) {
                copyC = switch (land.get(ePos).getState()) {
                    case State.HIDE -> Content.NONE;
                    case State.FLAG -> Content.MINE;
                    case State.D_FLAG -> Content.D_MINE;
                    case State.OPEN -> Content.SAFE;
                    default -> null;
                };
                deduLand.put(ePos, new Tile(copyC, State.OPEN));
            }
        }

        List<Pos> uPList = new ArrayList<>();

        for (Pos ePos : deduLand.keySet((p) -> deduLand.get(p).getContent() == Content.NONE)) {
            uPList.add(ePos);
        }

        int uCount = uPList.size();

        if (uCount == 0) {
            return false;
        }

        List<Content> uCList = new ArrayList<>(uCount);

        boolean uCListInitialized = false;

        Function<Integer, Content> toC = (b) -> switch (b) {
            case 0 -> Content.SAFE;
            case 1 -> Content.MINE;
            case 2 -> Content.D_MINE;
            default -> null;
        };

        List<Integer> elementCountList = new ArrayList<>(3);

        elementCountList.add(uCount); // safe
        elementCountList.add(
                land.count(Content.MINE) + 2 * land.count(Content.D_MINE)
                        - land.count(State.FLAG) - 2 * land.count(State.D_FLAG)); // mine
        // TODO: hardcoded
        elementCountList.add(1); // dMine

        for (int i = 0; i < Calc.patternOfChoose(elementCountList, uCount); i++) {
            List<Integer> chosenList = Calc.choose(i, elementCountList, uCount);
            for (int j = 0; j < Calc.patternOfRearrange(chosenList); j++) {
                List<Integer> cData = Calc.rearrange(j, chosenList);

                for (int k = 0; k < uCount; k++) {
                    Content c = toC.apply(cData.get(k));

                    deduLand.put(uPList.get(k), new Tile(c, State.OPEN));
                }

                deduLand.genDetec();

                deduLand.showData();

                // System.out.println("(" + i + ", " + j + "): "
                // + "(" + Calc.patternOfChoose(elementCountList, uCount) + ", " +
                // Calc.patternOfRearrange(chosenList) + ")");

                if (land.equalsOnDetecAt(deduLand, deduLand.getIncluded(pos.getAround(range, true)))) {
                    for (int l = 0; l < uCount; l++) {
                        Content c = toC.apply(cData.get(l));

                        if (!uCListInitialized) {
                            uCList.add(l, c);
                        } else if (c != uCList.get(l)) {
                            uCList.set(l, Content.NONE);
                        }
                    }

                    System.out.println("yes");

                    uCListInitialized = true;
                }

            }
        }

        if (!uCListInitialized) {
            return false;
        }

        boolean onceSucceed = false;

        for (int i = 0; i < uCount; i++) {
            Pos targetPos = uPList.get(i);
            if (pos.getAround(range, true).contains(targetPos)) {

                Predicate<Pos> f = switch (uCList.get(i)) {
                    case Content.SAFE -> ((p) -> open(p));
                    case Content.MINE -> ((p) -> flag(p));
                    case Content.D_MINE -> ((p) -> dFlag(p));
                    case Content.NONE -> null;
                    default -> null;
                };

                if (f != null) {
                    if (f.test(targetPos)) {
                        onceSucceed = true;
                    }
                }
            }
        }

        return onceSucceed;
    }

    public boolean deduce(Pos pos) {
        return land.get(pos).getState() == State.OPEN && (open(pos) || flag(pos));
    }

    public boolean deduce() {
        boolean loop = true;

        while (loop) {
            loop = false; // reset

            for (int i = 0; i <= 1; i++) {
                if (!loop) {
                    for (Pos ePos : land.keySet()) {
                        if (deduce(ePos, i)) {
                            loop = true; // once succeed, continue loop
                            break;
                        }
                    }
                }
            }
        }
        return true;
    }
}
