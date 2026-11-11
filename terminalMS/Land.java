package terminalMS;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

import terminalMS.Tile.ANSI;
import terminalMS.Tile.Content;
import terminalMS.Tile.State;

public class Land extends LinkedHashMap<Pos, Tile> {
    static final long LONG_MAX = 9223372036854775807L;

    private final long SEED;

    private Random random;
    private int startMineCount;
    private boolean genCompleted = false;

    public Land() {
        SEED = Math.round(Math.random() * LONG_MAX);
        random = new Random(SEED);
    }

    public Land(int xSize, int ySize, int mineCount) {
        this();
        startMineCount = mineCount;

        genPlainBox(xSize, ySize);
    }

    public void genPlainBox(int xSize, int ySize) {
        for (int j = 0; j < ySize; j++) {
            for (int i = 0; i < xSize; i++) {
                Pos targetPos = new Pos(i, j);
                Tile targetTile = new Tile(Content.NONE, State.NONE);
                this.put(targetPos, targetTile);
            }
        }
    }

    public void genDetail(Pos startPos) {
        genState();
        genContent(genContentData(startPos));
        genDetec();
        setGenCompleted(true);
    }

    public void genState() {
        for (Pos ePos : keySet()) {
            Tile targetTile = getTile(ePos);

            targetTile.setState(State.HIDE);
        }
    }

    public void genContent(List<Integer> contentData) {
        List<Pos> allPosList = keyList();

        for (int i = 0; i < allPosList.size(); i++) {
            Pos targetPos = allPosList.get(i);
            Tile targetTile = getTile(targetPos);

            targetTile.setState(State.HIDE);

            targetTile.setContent(switch (contentData.get(i)) {
                case 0 -> Content.SAFE;
                case 1 -> Content.MINE;
                default -> Content.NONE;
            });
        }

    }

    public List<Integer> genContentData(Pos startPos) {
        int mineCount = this.startMineCount;
        List<Integer> contentData;
        List<Pos> allPosList = keyList();
        List<Pos> aroundPosList = getIncludedfrom(startPos.getAround(1, true));

        int tileCount = keyList().size();

        int unknown = tileCount - aroundPosList.size();

        if (unknown < mineCount) {
            contentData = genComb(tileCount, mineCount);
        } else {
            contentData = genComb(unknown, mineCount);

            for (int i = 0; i < allPosList.size(); i++) {
                Pos targetPos = allPosList.get(i);

                if (aroundPosList.contains(targetPos)) {
                    contentData.add(i, 0);
                }
            }
        }

        return contentData;
    }

    public void genDetec() {
        for (Pos eOriginPos : keySet()) {
            for (Pos ePos : eOriginPos.getAroundEight()) {
                Tile targetTile = getTile(ePos);
                if (isIncluded(ePos) && getTile(eOriginPos).getContent() == Content.MINE) {
                    targetTile.setdetec(targetTile.getdetec() + 1);
                }
            }
        }
    }

    public List<Integer> genComb(int n, int r) {
        if (r > n) {
            throw new IllegalArgumentException("r:" + r + " is larger than n:" + n + "!");
        }

        List<Integer> list = new ArrayList<>();

        for (int i = 0; i < r; i++)
            list.add(1);
        for (int i = 0; i < n - r; i++)
            list.add(0);

        for (int i = 0; i < list.size(); i++) {
            Collections.swap(list, i, random.nextInt(0, n));
        }

        return list;
    }

    public boolean isIncluded(Pos pos) {
        return keySet().contains(pos);
    }

    public boolean isGenCompleted() {
        return this.genCompleted;
    }

    public void setGenCompleted(boolean genCompleted) {
        this.genCompleted = genCompleted;
    }

    public long getSeed() {
        return this.SEED;
    }

    public List<Pos> getIncludedfrom(List<Pos> posList) {
        List<Pos> list = new ArrayList<>();

        for (Pos ePos : posList) {
            if (isIncluded(ePos)) {
                list.add(ePos);
            }
        }

        return list;
    }

    public Tile getTile(Pos pos) {
        return this.get(pos);
    }

    public List<Pos> keyList() {
        List<Pos> keyList = new ArrayList<>();
        for (Pos ePos : keySet()) {
            keyList.add(ePos);
        }
        return keyList;
    }

    public String getAppearance(Pos pos) {
        int x = pos.x();
        int y = pos.y();
        boolean bright = ((x + y) % 2 == 0);
        Tile targetTile = getTile(pos);
        State targetState = targetTile.getState();
        StringBuilder sb = new StringBuilder();
        ANSI color;

        char indexX = (char) (x + CommandManager.CHAR_OFFSET);
        char indexY = (char) (y + CommandManager.CHAR_OFFSET);

        switch (targetState) {
            case State.HIDE:
                color = getHideColor(bright);

                sb.append(color.code()).append(indexX).append(indexY).append(ANSI.RESET.code());
                break;

            case State.NONE:
                color = getHideColor(bright);

                sb.append(color.code()).append(indexX).append(indexY).append(ANSI.RESET.code());
                break;

            case State.OPEN:
                if (targetTile.getContent() == Content.SAFE) {
                    if (bright) {
                        color = ANSI.BLACK_BG;
                    } else {
                        color = ANSI.DEEP_DARK_GRAY_BG;
                    }

                    sb.append(color.code()).append(targetTile.getDetecIcon());
                } else {
                    sb.append(targetTile.getContent().getIcon());
                }
                break;

            default: // FLAG, NONE
                color = getHideColor(bright);

                sb.append(color.code()).append(targetState.getIcon()).append(ANSI.RESET.code());
                break;
        }

        return sb.toString();
    }

    public ANSI getHideColor(boolean bright) {
        if (bright) {
            return ANSI.LIGHT_GRAY_BG;
        }
        return ANSI.DIM_LIGHT_GRAY_BG;
    }

    public void appendScale(StringBuilder sb, int n) {
        sb.append(ANSI.WHITE_BG.code())
          .append(ANSI.BLACK.code())
          .append(" ")
          .append((char) (n + CommandManager.CHAR_OFFSET))
          .append(ANSI.RESET.code());
    }

    public void showData() {
        System.out.println(getStatus());
        int[] box = getBox();

        StringBuilder sbScaleX = new StringBuilder();

        sbScaleX.append(ANSI.WHITE_BG.code()).append(ANSI.BLACK.code()).append("  ");
        for (int i = box[0]; i <= box[1]; i++) {
            appendScale(sbScaleX, i);
        }
        System.out.println(sbScaleX);

        for (int j = box[2]; j <= box[3]; j++) {
            StringBuilder sb = new StringBuilder();

            appendScale(sb, j);

            for (int i = box[0]; i <= box[1]; i++) {
                sb.append(getAppearance(new Pos(i, j)));

                if (i == box[1]) {
                    System.out.println(sb);
                }
            }
        }
    }

    public int[] getBox() {
        int[] ar = new int[4];

        List<Pos> allPosList = keyList();

        ar[0] = allPosList.get(0).x();
        ar[1] = ar[0];
        ar[2] = allPosList.get(0).y();
        ar[3] = ar[2];

        for (Pos ePos : allPosList) {
            int X = ePos.x();
            int Y = ePos.y();

            if (X < ar[0])
                ar[0] = X;
            if (X > ar[1])
                ar[1] = X;
            if (Y < ar[2])
                ar[2] = Y;
            if (Y > ar[3])
                ar[3] = Y;
        }

        return ar;
    }

    public String getStatus() {
        return "M:" + count(Content.MINE) + " F:" + count(State.FLAG);
    }

    public int count(Predicate<Tile> condition, Set<Pos> posSet) {
        int count = 0;

        for (Pos ePos : posSet) {
            if (isIncluded(ePos)) {
                if (condition.test(getTile(ePos))) {
                    count++;
                }
            }
        }

        return count;
    }

    public int count(Tile keyTile, Set<Pos> posSet) {
        State keyState = keyTile.getState();
        Content keyContent = keyTile.getContent();

        Predicate<Tile> condition;

        condition = (tile) -> (tile.getState() == keyState && tile.getContent() == keyContent);
        if (keyState != State.NONE && keyContent == Content.NONE) {
            condition = (tile) -> (tile.getState() == keyState);
        }
        if (keyState == State.NONE && keyContent != Content.NONE) {
            condition = (tile) -> (tile.getContent() == keyContent);
        }

        return count(condition, posSet);
    }

    public int count(State state, Set<Pos> posSet) {
        return count((tile) -> (tile.getState() == state), posSet);
    }

    public int count(State state, Pos originPos, int range, boolean includeOrigin) {
        Set<Pos> posSet = new HashSet<>(originPos.getAround(range, includeOrigin));
        return count(state, posSet);
    }

    public int count(State state) {
        return count(state, keySet());
    }

    public int count(Content content, Set<Pos> posSet) {
        return count((tile) -> (tile.getContent() == content), posSet);
    }

    public int count(Content content) {
        return count(content, keySet());
    }

    public enum Event {
        NONE,
        CLEAR,
        FAIL;
    }

    public Event getEvent() {
        int openSafe = 0;

        for (Pos ePos : keySet()) {
            Tile targetTile = getTile(ePos);
            if (targetTile.getState() == State.OPEN) {
                switch (targetTile.getContent()) {
                    case Content.MINE:
                        return Event.FAIL;
                    case Content.SAFE:
                        openSafe++;
                        break;
                    default:
                        break;
                }
            }
        }

        if (isGenCompleted() && openSafe == count(Content.SAFE)) {
            return Event.CLEAR;
        }

        return Event.NONE;
    }
}
