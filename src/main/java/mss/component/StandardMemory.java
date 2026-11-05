package mss.component;

import java.math.BigInteger;

import mss.model.Block2x2;
import mss.model.Matrix;
import mss.weight.WeightTable;

/**
 * Mémoire utilisée par Mémoire1, Mémoire2, Mémoire3 et les mémoires personnalisées.
 */
public final class StandardMemory extends Memory {

    /**
     * Crée la mémoire.
     *
     * @param name    nom unique, non vide
     * @param weights poids des sept actions
     */
    public StandardMemory(String name, WeightTable<MemoryAction> weights) {
        super(name, weights);
    }

    @Override
    protected void doStoreMatrix(MemoryBank bank, String spaceId, Matrix matrix) {
        bank.put(spaceId, matrix);
    }

    @Override
    protected Block2x2 doLoadBlock(MemoryBank bank, BlockAddress address) {
        return bank.readBlock(address.spaceId(), address.position());
    }

    @Override
    protected void doStoreBlock(MemoryBank bank, BlockAddress address, Block2x2 block) {
        bank.writeBlock(address.spaceId(), address.position(), block);
    }

    @Override
    protected void doStoreValue(MemoryBank bank, String spaceId, BigInteger value) {
        bank.putValue(spaceId, value);
    }
}
