package terminalMS;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

import terminalMS.Tile.ANSI;
import terminalMS.Tile.Content;
import terminalMS.Tile.State;

public class Land extends LinkedHashMap<Pos, Tile> {
    private final long SEED;

    private final Random random;
    private int startMineCount;
    private boolean genCompleted = false;

    public Land() {
        SEED = Math.round(Math.random() * Long.MAX_VALUE);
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
                Tile target = new Tile(Content.NONE, State.NONE);
                this.put(targetPos, target);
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
            get(ePos).setState(State.HIDE);
        }
    }

    public void genContent(List<Integer> contentData) {
        int i = 0;
        for (Pos ePos : keySet()) {
            get(ePos)
                    .setState(State.HIDE)
                    .setContent(switch (contentData.get(i)) {
                        case 0 -> Content.SAFE;
                        case 1 -> Content.MINE;
                        default -> Content.NONE;
                    });

            i++;
        }

    }

    public List<Integer> genContentData(Pos startPos) {
        int mCount = this.startMineCount;
        List<Integer> contentData;
        Set<Pos> aroundPosSet = getIncluded(startPos.getAround(1, true));

        int tCount = keySet().size();

        int uCount = tCount - aroundPosSet.size();

        if (uCount < mCount) {
            contentData = Calc.comb(tCount, mCount, random);
        } else {
            contentData = Calc.comb(uCount, mCount, random);

            int i = 0;
            for (Pos ePos : keySet()) {
                if (aroundPosSet.contains(ePos)) {
                    contentData.add(i, 0);
                }

                i++;
            }
        }

        return contentData;
    }

    public void genDetec() {
        for (Pos eOriginPos : keySet()) { // reset
            get(eOriginPos).setDetec(0);
        }
        
        for (Pos eOriginPos : keySet()) {
            if (get(eOriginPos).getContent() == Content.MINE) {
                for (Pos ePos : getIncluded(eOriginPos.getAround(1, true))) {
                    get(ePos).addDetec();
                }
            }
        }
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

    public Set<Pos> getIncluded(Set<Pos> posSet) {
        Set<Pos> set = new LinkedHashSet<>();

        for (Pos ePos : posSet) {
            if (isIncluded(ePos)) {
                set.add(ePos);
            }
        }

        return set;
    }

    public String getAppearance(Pos pos) {
        if (!isIncluded(pos)) {
            return Tile.filling;
        }

        boolean bright = ((pos.x() + pos.y()) % 2 == 0);

        return get(pos).getAppearance(pos.getSTNumeralXY(), bright);
    }

    public String getScaleAppearance(int n) {
        return Tile.fillingColor + " " + Calc.toSTNumeral(n) + ANSI.RESET.code();
    }

    public void showData() {
        landBox lb = getLandBox();
        StringBuilder sb = new StringBuilder();

        for (int j = lb.minY - 1; j <= lb.maxY; j++) {
            for (int i = lb.minX - 1; i <= lb.maxX; i++) {
                boolean top = (j == lb.minY - 1);
                boolean left = (i == lb.minX - 1);
                boolean right = (i == lb.maxX);

                if (top && left)
                    sb.append(Tile.filling);
                if (top && !left)
                    sb.append(getScaleAppearance(i));
                if (top && right)
                    sb.append(" " + getStatus());

                if (!top && left)
                    sb.append(getScaleAppearance(j));
                if (!top && !left)
                    sb.append(getAppearance(new Pos(i, j)));

                if (right)
                    sb.append("\n");
            }
        }
        System.out.print(sb);
    }

    public record landBox(int minX, int maxX, int minY, int maxY) {
    }

    public landBox getLandBox() {
        if (keySet().isEmpty()) {
            throw new IllegalArgumentException("keySet is empty!");
        }

        int minX = 0;
        int maxX = 0;
        int minY = 0;
        int maxY = 0;

        boolean initialized = false;

        for (Pos ePos : keySet()) {
            int x = ePos.x();
            int y = ePos.y();

            if (!initialized) {
                minX = x;
                maxX = x;
                minY = y;
                maxY = y;
                initialized = true;
                continue;
            }

            if (x < minX)
                minX = x;
            if (x > maxX)
                maxX = x;
            if (y < minY)
                minY = y;
            if (y > maxY)
                maxY = y;
        }

        return new landBox(minX, maxX, minY, maxY);
    }

    public String getStatus() {
        return "M:" + count(Content.MINE) + " F:" + count(State.FLAG);
    }

    public int count(Predicate<Tile> condition, Set<Pos> posSet) {
        int count = 0;

        for (Pos ePos : posSet) {
            if (isIncluded(ePos)) {
                if (condition.test(get(ePos))) {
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
            Tile target = get(ePos);
            if (target.getState() == State.OPEN) {
                switch (target.getContent()) {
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

    public boolean equalsOnDetecAt(Land land) {
        return equalsOnDetecAt(land, keySet());
    }

    public boolean equalsOnDetecAt(Land land, Set<Pos> posSet) {
        for (Pos ePos : posSet) {
            if (!this.isIncluded(ePos)) {
                return false;
            }
            if (land.get(ePos).getDetec() != this.get(ePos).getDetec()) {
                return false;
            }
        }
        return true;
    }

    public Set<Pos> keySet(Predicate<Tile> condition) {
        Set<Pos> set = new LinkedHashSet<>();

        for (Pos ePos : keySet()) {
            if (condition.test(get(ePos))) {
                set.add(ePos);
            }
        }

        return set;
    }

    public Land extract(Predicate<Tile> condition) {
        Land land = new Land();

        for (Pos ePos : keySet()) {
            if (condition.test(get(ePos))) {
                land.put(ePos, get(ePos));
            }
        }

        return land;
    }

    public Land getInner() {
        Land land = new Land();
        landBox lb = this.getLandBox();

        for (int j = lb.minY + 1; j <= lb.maxY -1; j++) {
            for (int i = lb.minX + 1; i <= lb.maxX -1; i++) {
                Pos targetPos = new Pos(i, j);
                land.put(targetPos, this.get(targetPos));
            }
        }
        return land;
    }

    public Land get() {
        Land land = new Land();
        landBox lb = this.getLandBox();

        for (int j = lb.minY + 1; j <= lb.maxY -1; j++) {
            for (int i = lb.minX + 1; i <= lb.maxX -1; i++) {
                Pos targetPos = new Pos(i, j);
                land.put(targetPos, this.get(targetPos));
            }
        }
        return land;
    }
}
