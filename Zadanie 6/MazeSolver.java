import java.util.*;

 class MazeSolver implements Maze {
    int boardRows = -1;
    int boardCols = -1; 
    boolean[][] board;
   
    @Override
    public void rows(int rows){
        boardRows = rows;
        isBoardCreated();
    }
    @Override
    public void cols(int cols){
        boardCols = cols;
        isBoardCreated();
    }

    @Override
    public void occupiedSquare(Set<Square> squares){
        for(Square s : squares){
            board[s.col()][s.row()] = true;
        }
    }

    @Override
    public List<Integer> howFar(){
        List<Integer> highestRowList = new ArrayList<>(){};
        for(int i = 0; i < boardCols; i++){
            Set<Square> alreadyBeenThere = new HashSet<>(){};
            int[] areaCounter = {0};
            int[] highestRow = {0};
            Square square = new Square(i,0);

            checkNeighbors(square, alreadyBeenThere, areaCounter, highestRow);
            highestRowList.add(highestRow[0]);

        }
        return highestRowList;
    }

    @Override
    public List<Integer> area(){
        List<Integer> areaCounted = new ArrayList<>(){};
        
        for(int i = 0; i < boardCols; i++){
            Set<Square> alreadyBeenThere = new HashSet<>(){};
            int[] areaCounter = {0};
            int[] highestRow = {0};
            Square square = new Square(i,0);

            checkNeighbors(square, alreadyBeenThere, areaCounter, highestRow);
            areaCounted.add(areaCounter[0]);
        
        }
        return areaCounted;
    }
    
    @Override
    public Set<Square> unreachableSquares(){
        Set<Square> notEmpty = new HashSet<>();
        Set<Square> allSquaresEver = new HashSet<>();

        for(int i = 0; i < boardCols; i++){
            Set<Square> alreadyBeenThere = new HashSet<>(){};
            int[] areaCounter = {0};
            int[] highestRow = {0};
            Square square = new Square(i,0);
            checkNeighbors(square, alreadyBeenThere, areaCounter, highestRow);
            for(int j = 0; j < boardRows; j++){
                if(board[i][j] == true){
                    Square notEmptySquare = new Square(i,j);
                    notEmpty.add(notEmptySquare);
                }
            } 
            notEmpty.addAll(alreadyBeenThere);
        } 
        
        for(int i = 0; i < boardCols; i++){
            for(int j = 0; j < boardRows; j++){
                allSquaresEver.add(new Square(i,j));
            }
        }

        Set<Square> hasntBeenThereEver = new HashSet<>(allSquaresEver);
        hasntBeenThereEver.removeAll(notEmpty);
        return hasntBeenThereEver;
    }
        
    

    void isBoardCreated(){
        if(boardRows >= 0 && boardCols >= 0 && board == null) board = new boolean[boardCols][boardRows];
    }
    
    void checkNeighbors(Square square, Set<Square> alreadyBeenThere, int[] areaCounter, int[] highestRow){
        
        if(board[square.col()][square.row()] == false){
        
            if(!alreadyBeenThere.contains(square)){
                alreadyBeenThere.add(square); 
                areaCounter[0]++;  
            }
            if(square.row() > highestRow[0]) highestRow[0] = square.row();

                Set<Square> squareNeighbors = square.neighbours();
                for(Square s : squareNeighbors){
                    if (s.col() >= 0 && s.col() < boardCols && s.row() >= 0 && s.row() < boardRows){
                            if(!alreadyBeenThere.contains(s)) checkNeighbors(s ,alreadyBeenThere,areaCounter, highestRow);
                    }
                }
        }
    }
}