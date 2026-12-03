import java.util.*;

public abstract class BaseStorage {

    public abstract void add(House house);

    public abstract House getById(int id);

    public abstract boolean update(int id, House updatedHouse);

    public abstract boolean remove(int id);

    public abstract void clear();

    public abstract int size();

    public abstract Collection<House> getAll();
}
