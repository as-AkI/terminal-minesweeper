package terminalMS;

import java.util.ArrayList;
import java.util.List;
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
            aroundSafe = (target.getDetec() - land.count(State.FLAG, pos, 1, true) == 0);
        }

        if (target.getContent() == Content.SAFE && aroundSafe) {
            List<Pos> aroundPosList = pos.getAround(1, false);

            Pos targetPos;

            for (int i = 0; i < aroundPosList.size(); i++) {
                targetPos = aroundPosList.get(i);

                if (land.isIncluded(targetPos) && land.get(targetPos).getState() == State.HIDE) {
                    open(targetPos);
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
        if (range == 1 && deduce(pos)) {
            return true;
        }

        Land deduLand = new Land();

        for (Pos ePos : pos.getAround(range + 1, true)) {
            Content copyC = null;
            if (land.isIncluded(ePos)) {
                copyC = switch (land.get(ePos).getState()) {
                    case State.HIDE -> Content.NONE;
                    case State.FLAG -> Content.MINE;
                    case State.OPEN -> Content.SAFE;
                    default -> null;
                };
            } else { // out of land
                copyC = Content.NONE;
            }

            deduLand.put(ePos, new Tile(copyC, State.OPEN));
        }
        

        List<Pos> uPList = deduLand.keyList((Tile) -> Tile.getContent() == Content.NONE);

        int uCount = uPList.size();

        if (uCount == 0) {
            return false;
        }

        List<Content> uCList = new ArrayList<>(uCount);

        boolean uCListInitialized = false;

        Function<Byte, Content> byteToC = (b) -> switch (b) {
            case 0 -> Content.SAFE;
            case 1 -> Content.MINE;
            default -> null;
        };

        for (long i = 0; i < Math.powExact(2L, uCount); i++) {
            byte[] cData = Calc.toNAryArray(i, (byte) 2, uCount);

            for (int j = 0; j < uCount; j++) {
                Content c = byteToC.apply(cData[j]);

                deduLand.put(uPList.get(j), new Tile(c, State.OPEN));
            }

            deduLand.genDetec();

            if (land.equalsOnDetecFrom(deduLand.getInner())) {
                for (int j = 0; j < uCount; j++) {
                    Content c = byteToC.apply(cData[j]);

                    if (!uCListInitialized) {
                        uCList.add(j, c);
                    } else if (c != uCList.get(j)) {
                        uCList.set(j, Content.NONE);
                    }
                }

                uCListInitialized = true;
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
        if (land.get(pos).getState() != State.OPEN) {
            return false;
        }

        List<Pos> uList = new ArrayList<>();

        int uCount = 0;
        int fCount = 0;

        for (Pos ePos : land.getIncluded(pos.getAround(1, true))) {
            switch (land.get(ePos).getState()) {
                case State.HIDE:
                    uList.add(ePos);
                    uCount++;
                    break;

                case State.FLAG:
                    fCount++;
                    break;

                default: // OPEN
                    break;
            }
        }

        if (uList.size() == 0) {
            return false;
        }

        int netDetec = land.get(pos).getDetec() - fCount;

        Predicate<Pos> f = null;

        if (netDetec == uCount) {
            f = (p) -> flag(p);
        } else if (netDetec == 0) {
            f = (p) -> open(p);
        }

        if (f != null) {
            for (Pos ePos : uList) {
                f.test(ePos);
            }
            return true;
        }

        return false;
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
