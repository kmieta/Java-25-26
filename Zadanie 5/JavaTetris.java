import java.util.*;

public class JavaTetris implements Tetris {
    int wellRows;
    int wellCols = -1;
    boolean[][] well;

    @Override
    public void rows(int rows){
        wellRows = rows;
        isWellCreated();
    }

    @Override
    public void cols(int cols){
        wellCols = cols;
        isWellCreated();
    }

    @Override
    public void drop(Block block){
        Set<Position> blockInAWell = changeBlockParameters(block);
        List<Position> sortedBlockInAWell = new ArrayList<>(blockInAWell);
        sortedBlockInAWell.sort(Comparator.comparingInt(Position::col));
        List<Position> lowestBlockInABlock = lowestBlockInACol(sortedBlockInAWell);

        int minFall = howMuchCanBeLowered(lowestBlockInABlock, 0);

        for (Position p : sortedBlockInAWell){
            int newCol = p.col();
            int newRow = p.row() - minFall;
            well[newCol][newRow] = true;
        }

        deleteRow();
    }

    @Override
    public void optimalDrop(Block block){
        Set<Position> blockInAWell = changeBlockParameters(block);
        List<Position> sortedBlockInAWell = new ArrayList<>(blockInAWell);
        sortedBlockInAWell.sort(Comparator.comparingInt(Position::col));
        List<Position> lowestBlockInABlock = lowestBlockInACol(sortedBlockInAWell);

        int leftMostCol = sortedBlockInAWell.get(0).col();
        int rightMostCol = sortedBlockInAWell.get(sortedBlockInAWell.size() -1).col();

        int minCol = -leftMostCol;
        int maxCol = (wellCols -1) - rightMostCol;
        int bestFall = -1;
        int bestPos = minCol;

        for(int i = minCol; i <= maxCol; i++){
            int minFall = howMuchCanBeLowered(lowestBlockInABlock, i);
            if(minFall > bestFall || (minFall == bestFall && i < bestPos)){
                bestFall = minFall;
                bestPos = i;
            }
        }

        for(Position p : sortedBlockInAWell){
            int finalCol = p.col() + bestPos;
            int finalRow = p.row() - bestFall;
            well[finalCol][finalRow] = true;
        }

        deleteRow();
    }

    @Override
    public List<Integer> state(){
        List<Integer> highestRowInAWell = new ArrayList<>(){};

        for(int i = 0; i< wellCols; i++){
            Integer maxRow = 0;
            for(int j = 1; j <= wellRows; j++){
                if(well[i][j] == true){
                    if(j > maxRow) maxRow = j;
                }
            }
            highestRowInAWell.add(maxRow);
        }

        return highestRowInAWell;
    }

    void isWellCreated(){
        if (wellRows > 0 && wellCols >= 0 && well == null) well = new boolean[wellCols][wellRows+1];
    }


    Set<Position> changeBlockParameters(Block block){
        int baseRow = block.base().row();
        int baseCol = block.base().col();
        Set<Position> blockInAWell = new HashSet<>();

        blockInAWell.add(new Position(baseCol, baseRow));
        for(Vector v : block.squares()){
            int realCol = baseCol + v.dCol();
            int realRow = baseRow + v.dRow();
            blockInAWell.add(new Position(realCol,realRow));
        }

        return blockInAWell;
    }


    List<Position> lowestBlockInACol(List<Position> sortedBlockInAWell){
        List<Position> lowestBlockInABlock = new ArrayList<>();
        int currentCol = -1;
        Position lowestInCol = null;

        for(Position p : sortedBlockInAWell){
            if(p.col() != currentCol){
                if(lowestInCol != null) lowestBlockInABlock.add(lowestInCol);
                currentCol = p.col();
                lowestInCol = p;
            } else {
                if (p.row() < lowestInCol.row()) lowestInCol = p;
            }
        }

        if (lowestInCol != null) lowestBlockInABlock.add(lowestInCol);
        return lowestBlockInABlock;
    }

    void deleteRow(){
        for(int i = 1; i < wellRows; i++){
            int filledCols = 0;
            for(int j = 0; j < wellCols; j++){
                if(well[j][i] == true) filledCols++;
            }
            if(filledCols == wellCols){
                for(int j = i; j < wellRows - 1; j++){
                    for(int k = 0; k < wellCols; k++){
                        well[k][j] = well[k][j + 1];
                    }
                }
                for(int k = 0; k < wellCols; k++){
                    well[k][wellRows - 1] = false;
                }
                i--;
            }
        }
    }

    int howMuchCanBeLowered(List<Position> lowestBlockInABlock, int colShift){
        int minFall = -1;

        for(Position p : lowestBlockInABlock){
            int getLowered = 0;
            int pRow = p.row();
            int pCol = p.col() + colShift;

            for(int i = pRow - 1; i >= 1; i--){
                if(well[pCol][i]) break;
                getLowered++;
            }
            if(minFall == -1 || getLowered < minFall) minFall = getLowered;
        }

        return minFall;
    }
}