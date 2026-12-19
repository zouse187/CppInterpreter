package types;

import static java.util.stream.Collectors.joining;

import java.util.List;

public record FunType(List<Type> params, Type type) implements Type {
  @Override
  public String name() {
    return "(" + params.stream().map(Type::name).collect(joining(", ")) + ") -> " + type.name();
  }
}
