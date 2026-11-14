package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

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

    public boolean open(Pos pos) {
        if (!land.isGenCompleted()) {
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

        Consumer<Pos> f = null;

        if (netDetec == uCount) {
            f = (p) -> flag(p);
        } else if (netDetec == 0) {
            f = (p) -> open(p);
        }

        if (f != null) {
            for (Pos ePos : uList) {
                f.accept(ePos);
            }
            return true;
        }

        return false;
    }

    public boolean deduce(Pos pos, int range) {
        Land deduLand = new Land();
        deduLand.setGenCompleted(true);

        List<Pos> uPList = new ArrayList<>();

        int uCount = 0;

        for (Pos ePos : pos.getAround(range, true)) {
            if (land.isIncluded(ePos)) {
                switch (land.get(ePos).getState()) {
                    case State.HIDE:
                        deduLand.put(ePos, new Tile(Content.NONE, State.OPEN));
                        uPList.add(ePos);
                        break;

                    case State.FLAG:
                        deduLand.put(ePos, new Tile(Content.MINE, State.OPEN));
                        break;

                    default: // OPEN
                        deduLand.put(ePos, new Tile(Content.SAFE, State.OPEN));
                        break;
                }
            } else { // out of land
                deduLand.put(ePos, new Tile(Content.SAFE, State.OPEN));
            }
        }

        uCount = uPList.size();

        List<Content> uCList = new ArrayList<>(uCount);
        for (int i = 0; i < uCount; i++) {
            uCList.add(Content.NONE);
        }

        boolean uCListInitialized = false;

        for (long i = 0; i < Math.powExact(2L, uCount); i++) {
            byte[] ar = Calc.toNAryArray(i, (byte) 2, uCount);

            for (int j = 0; j < uCount; j++) {
                Content c = switch (ar[j]) {
                    case 0 -> Content.SAFE;
                    case 1 -> Content.MINE;
                    default -> Content.NONE;
                };

                deduLand.put(uPList.get(j), new Tile(c, State.OPEN));
            }

            for (Pos ePos : deduLand.keySet()) {
                deduLand.get(ePos).setDetec(0);
            }

            deduLand.genDetec();

            if (land.equalsOnDetecAround(deduLand, pos)) {
                for (int j = 0; j < uCount; j++) {
                    Content c = switch (ar[j]) {
                        case 0 -> Content.SAFE;
                        case 1 -> Content.MINE;
                        default -> Content.NONE;
                    };
                    if (!uCListInitialized || c == Content.NONE) {
                        uCList.add(j, c);
                    }
                }

                uCListInitialized = true;
            }
        }

        if (!uCListInitialized) {
            return false;
        }

        for (int i = 0; i < uCount; i++) {
            Pos targetPos = uPList.get(i);
            if (pos.getAround(1, true).contains(targetPos)) {
                if (uCList.get(i) == Content.SAFE) {
                    open(targetPos);
                }
                if (uCList.get(i) == Content.MINE) {
                    flag(targetPos);
                }
            }
        }

        return true;
    }
}
