package dutswallet.persistencia;

import dutswallet.modelo.Identificable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface Repositorio<T extends Identificable> {
    public void guardar(T var1);

    public void guardarTodos(Collection<? extends T> var1);

    public Optional<T> buscarPorId(String var1);

    public List<T> listar();

    public boolean eliminar(String var1);

    public int contar();
}

