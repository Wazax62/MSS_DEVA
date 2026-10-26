package mss.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import mss.TestFixtures;
import mss.exception.InvalidMatrixException;
import org.junit.jupiter.api.Test;

class MatrixTest {

    @Test
    void inputOf_matrice4x4_creeMatrice() throws InvalidMatrixException {
        Matrix matrix = Matrix.inputOf(TestFixtures.SEL_MATRIX_A);

        assertEquals(MatrixSize.FOUR, matrix.size());
        assertEquals(2, matrix.get(3, 0));
    }

    @Test
    void of_matriceNonCarree_lanceException() {
        int[][] values = {{1, 2}, {3}};

        assertThrows(InvalidMatrixException.class, () -> Matrix.of(values));
    }

    @Test
    void of_dimension3_lanceException() {
        int[][] values = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};

        assertThrows(InvalidMatrixException.class, () -> Matrix.of(values));
    }

    @Test
    void inputOf_matrice1x1_lanceException() {
        int[][] values = {{5}};

        assertThrows(InvalidMatrixException.class, () -> Matrix.inputOf(values));
    }

    @Test
    void of_tableauModifieApresCreation_matriceInchangee() throws InvalidMatrixException {
        int[][] values = {{1, 2}, {3, 4}};
        Matrix matrix = Matrix.of(values);

        values[0][0] = 99;

        assertEquals(1, matrix.get(0, 0));
    }

    @Test
    void blockAt_blocBasDroite_retourneBloc() {
        Matrix matrix = TestFixtures.sequential(4);

        Block2x2 block = matrix.blockAt(new BlockPosition(1, 1));

        assertEquals(new Block2x2(11, 12, 15, 16), block);
    }

    @Test
    void blocksOf_matrice8x8_suitOrdreDesQuadrants() {
        List<BlockPosition> positions = BlockDecomposer.blocksOf(MatrixSize.EIGHT);

        assertEquals(16, positions.size());
        assertEquals(List.of(new BlockPosition(0, 0), new BlockPosition(0, 1),
                new BlockPosition(1, 0), new BlockPosition(1, 1), new BlockPosition(0, 2)),
                positions.subList(0, 5));
    }

    @Test
    void blocksOf_matrice16x16_retourne64Blocs() {
        assertEquals(64, BlockDecomposer.blocksOf(MatrixSize.SIXTEEN).size());
    }
}
