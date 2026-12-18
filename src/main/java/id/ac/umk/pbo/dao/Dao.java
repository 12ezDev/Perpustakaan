package id.ac.umk.pbo.dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {
    void simpan(T entity) throws SQLException;
    void ubah(T entity) throws SQLException;
    void hapus(Object id) throws SQLException;
    List<T> cariSemua() throws SQLException;
}
