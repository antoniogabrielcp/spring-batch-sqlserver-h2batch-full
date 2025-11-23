#!/bin/bash
# Start SQL Server in background
/opt/mssql/bin/sqlservr &

echo "⏳ Aguardando SQL Server iniciar..."
sleep 15

echo "🚀 Executando scripts de inicialização..."
for f in /docker-entrypoint-initdb.d/*.sql
do
  echo "→ Executando $f"
  /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P $MSSQL_SA_PASSWORD -i "$f"
done

wait