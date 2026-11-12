package terminalMS;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import terminalMS.Tile.Content;
import terminalMS.Tile.State;

public class Sweeper {
    private final Land land;

    Sweeper (Land land) {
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

        Tile targetTile = land.getTile(pos);

        if (targetTile.getState() == State.HIDE) {
            targetTile.setState(State.OPEN);
            aroundSafe = (targetTile.getDetec() == 0);
        } else {
            // consider flag
            aroundSafe = (targetTile.getDetec() - land.count(State.FLAG, pos, 1, true) == 0);
        }

        if (targetTile.getContent() == Content.SAFE && aroundSafe) {
            List<Pos> aroundPosList = pos.getAroundEight();

            Pos targetPos;

            for (int i = 0; i < aroundPosList.size(); i++) {
                targetPos = aroundPosList.get(i);

                if (land.isIncluded(targetPos) && land.getTile(targetPos).getState() == State.HIDE) {
                    open(targetPos);
                }
            }

            return true;
        }

        return false;
    }

    public boolean flag(Pos pos) {
        if (land.isIncluded(pos)) {
            Tile targetTile = land.getTile(pos);
            switch (targetTile.getState()) {
                case State.HIDE:
                    targetTile.setState(State.FLAG);
                    return true;

                case State.FLAG:
                    targetTile.setState(State.HIDE);
                    return true;

                default:
                    return false;
            }
        }
        return false;
    }

    public boolean info(Pos pos) {
        if (land.isIncluded(pos)) {
            Tile targetTile = land.getTile(pos);
            System.out.println(
                    "pos:" + pos +
                            ", state:" + targetTile.getState() +
                            ", content:" + targetTile.getContent() +
                            ", detec:" + targetTile.getDetec());
            return true;
        }
        return false;
    }

    public boolean info() {
        System.out.println("seed:" + land.getSeed());
        return true;
    }

    public boolean deduce(Pos pos) {
        if (land.getTile(pos).getState() != State.OPEN) {
            return false;
        }

        Map<Pos, Tile> deduLand = new Land();

        List<Pos> uList = new ArrayList<>();
        List<Pos> fList = new ArrayList<>();

        int uCount = 0;
        int fCount = 0;

        for (Pos ePos : pos.getAround(1, true)) {
            if (land.isIncluded(ePos)) {
                switch (land.getTile(ePos).getState()) {
                    case State.HIDE:
                        deduLand.put(ePos, new Tile(Content.NONE, State.HIDE));
                        uList.add(ePos);
                        uCount++;
                        break;

                    case State.FLAG:
                        deduLand.put(ePos, new Tile(Content.MINE, State.FLAG));
                        fList.add(ePos);
                        fCount++;
                        break;

                    default: // OPEN
                        deduLand.put(ePos, new Tile(Content.SAFE, State.OPEN));
                        break;
                }
            } else { // out of land
                deduLand.put(ePos, new Tile(Content.SAFE, State.OPEN));
            }
        }

        int netDetec = land.getTile(pos).getDetec() - fCount;

        if(netDetec == uCount) {
            for (Pos ePos : uList) {
                this.flag(ePos);
            }
            return true;
        }
        if(netDetec == 0) {
            for (Pos ePos : uList) {
                this.open(ePos);
            }
            return true;
        }
        return false;
    }
}
