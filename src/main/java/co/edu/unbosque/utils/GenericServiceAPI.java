package co.edu.unbosque.utils;

import java.io.Serializable;

import java.util.List;

import co.edu.unbosque.entity.Producto;

public interface GenericServiceAPI<T, ID extends Serializable> {

	T save(T entity);

	void delete(ID id);

	T get(ID id);

	List<T> getAll();

	
}
