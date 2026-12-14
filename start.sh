#!/bin/bash

RAIZ=$(pwd)
PUERTO_BACK=8080
PUERTO_FRONT=4200
SESION="managewithease"

# 1. Liberar puertos locales
liberar_puerto() {
    local puerto=$1
    if fuser "$puerto/tcp" >/dev/null 2>&1; then
        echo " Puerto $puerto ocupado. Deteniendo proceso previo..."
        fuser -k -9 "$puerto/tcp" >/dev/null 2>&1
        sleep 1
    else
        echo " Puerto $puerto libre."
    fi
}

echo "1. Verificando y liberando puertos locales..."
liberar_puerto $PUERTO_BACK
liberar_puerto $PUERTO_FRONT

# 2. Limpiar sesión previa de terminales si existe
tmux kill-session -t $SESION 2>/dev/null

# 3. Limpiar y levantar Docker
echo "2. Verificando contenedores e imágenes previas de Docker..."
if [ -n "$(docker compose ps -aq 2>/dev/null)" ] || [ -n "$(docker compose images -q 2>/dev/null)" ]; then
    echo " Contenedores o imágenes previas detectadas. Eliminando..."
    docker compose down --rmi local --remove-orphans
else
    echo " No hay contenedores ni imágenes previas."
fi

echo "3. Construyendo y levantando Docker limpio..."
docker compose up -d --build

# 4. Crear terminales divididas interactivas con tmux
echo "4. Iniciando Backend y Frontend en terminales divididas..."

# Crea la sesión con el Backend en el panel izquierdo
tmux new-session -d -s $SESION -c "$RAIZ/Backend/proyect"
tmux send-keys -t $SESION "./mvnw spring-boot:run" C-m

# Divide la pantalla verticalmente y lanza el Frontend en el panel derecho
tmux split-window -h -t $SESION -c "$RAIZ/frontend"
tmux send-keys -t $SESION "npm i && npx ng serve" C-m

# Habilita el uso del ratón para hacer clic entre terminales y hacer scroll
tmux set -g mouse on

# Entra a la sesión interactiva
tmux attach -t $SESION
