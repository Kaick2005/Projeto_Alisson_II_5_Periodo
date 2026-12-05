export interface RecipeIngredient {
  nome: string;
  quantidade: number;
  unidade: string;
}

export interface Recipe {
  id: number;
  nome: string;
  categoria: string;
  descricao: string;
  porcoes: number;
  modoPreparo: string;
  tempoPreparoMinutos: number;
  dificuldade: string;
  status: 'RASCUNHO' | 'PUBLICADA' | 'INATIVA';
  autor: string;
  ingredientes: RecipeIngredient[];
}

export interface RecipePage {
  content: Recipe[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  sort: unknown[];
}

export interface RecipeRequest {
  nome: string;
  categoria: string;
  descricao: string;
  porcoes: number;
  modoPreparo: string;
  tempoPreparoMinutos: number;
  dificuldade: string;
  ingredientes: RecipeIngredient[];
}

export interface Preparation {
  id: number;
  receitaId: number;
  receitaNome: string;
  tempoPreparoMinutos: number;
  inicio: string;
  porcoes: number;
  status: 'AGENDADO' | 'EM_PREPARO' | 'CONCLUIDO' | 'CANCELADO';
}

export interface UsageReport {
  totalAgendados: number;
  totalEmPreparo: number;
  totalConcluidos: number;
  totalCancelados: number;
  tempoTotalPreparoMinutos: number;
  receitasMaisAgendadas: { receitaId: number; nome: string; totalAgendamentos: number }[];
}
